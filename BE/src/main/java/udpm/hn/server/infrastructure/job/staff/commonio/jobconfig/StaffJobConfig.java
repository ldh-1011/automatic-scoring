package udpm.hn.server.infrastructure.job.staff.commonio.jobconfig;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.*;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.excel.RowMapper;
import org.springframework.batch.item.excel.poi.PoiItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import udpm.hn.server.infrastructure.job.staff.commonio.StaffProcessor;
import udpm.hn.server.infrastructure.job.staff.commonio.StaffRowMapper;
import udpm.hn.server.infrastructure.job.staff.commonio.StaffWriter;
import udpm.hn.server.infrastructure.job.staff.model.response.TransferStaffRole;
import udpm.hn.server.infrastructure.job.staff.model.request.StaffExcelRequest;

import java.io.File;

@Configuration
@Slf4j
@EnableTransactionManagement
public class StaffJobConfig {

    @Setter(onMethod_ = { @Autowired }, onParam_ = { @Qualifier("transactionManager") })
    private PlatformTransactionManager transactionManager;

    @Value("${file.upload.staff.path}")
    private String fullPath;

    @Bean
    @StepScope
    public ItemReader<StaffExcelRequest> excelStaffReader(
            @Value("#{jobParameters['staffExcelFileName']}") String path) {
        try {
            PoiItemReader<StaffExcelRequest> reader = new PoiItemReader<>();
            Resource resource = new FileSystemResource(new File(fullPath + "/" + path));

            if (!resource.exists()) {
                throw new RuntimeException("Could not read the file!");
            }

            reader.setResource(resource);
            reader.open(new ExecutionContext());
            reader.setLinesToSkip(1);
            reader.setRowMapper(rowMapper());
            return reader;
        } catch (Exception e) {
            log.error("Error reading excel file: {}", e.getMessage());
            return null;
        }
    }

    RowMapper<StaffExcelRequest> rowMapper() {
        return new StaffRowMapper();
    }

    @Bean
    @StepScope
    @Qualifier("staffExcelProcessor") // Đổi tên
    public ItemProcessor<StaffExcelRequest, TransferStaffRole> staffExcelProcessor(
            udpm.hn.server.infrastructure.job.staff.repository.ConfigStaffCustomRepository staffCustomRepository,
            udpm.hn.server.infrastructure.job.staff.repository.ConfigMajorFacilityCustomRepository majorFacilityCustomRepository,
            udpm.hn.server.repository.StaffMajorFacilityRepository staffMajorFacilityRepository,
            udpm.hn.server.utils.HistoryLogUtils historyLogUtils,
            udpm.hn.server.infrastructure.config.global.GlobalVariables globalVariables,
            udpm.hn.server.utils.UserContextHelper userContextHelper) {
        StaffProcessor processor = new StaffProcessor();
        processor.setStaffCustomRepository(staffCustomRepository);
        processor.setMajorFacilityCustomRepository(majorFacilityCustomRepository);
        processor.setStaffMajorFacilityRepository(staffMajorFacilityRepository);
        processor.setHistoryLogUtils(historyLogUtils);
        processor.setGlobalVariables(globalVariables);
        processor.setUserContextHelper(userContextHelper);
        return processor;
    }

    @Bean
    @StepScope
    public ItemWriter<TransferStaffRole> excelStaffWriter(
            udpm.hn.server.infrastructure.job.staff.repository.ConfigStaffCustomRepository staffCustomRepository,
            udpm.hn.server.infrastructure.job.staff.repository.ConfigStaffMajorFacilityRepository staffMajorFacilityRepository) {
        StaffWriter writer = new StaffWriter();
        writer.setStaffCustomRepository(staffCustomRepository);
        writer.setStaffMajorFacilityRepository(staffMajorFacilityRepository);
        return writer;
    }

    // Ha sua
    @Bean
    Step firstStepStaff(
            @Qualifier("excelStaffReader") ItemReader<StaffExcelRequest> excelStaffReader,
            @Qualifier("staffExcelProcessor") ItemProcessor<StaffExcelRequest, TransferStaffRole> staffExcelProcessor,
            @Qualifier("excelStaffWriter") ItemWriter<TransferStaffRole> excelStaffWriter,
            JobRepository jobRepository) {
        return new StepBuilder("Import Staff To Database - Step", jobRepository)
                // Dùng chunk lớn, commit một lần để rollback toàn bộ khi có lỗi
                .<StaffExcelRequest, TransferStaffRole>chunk(1000, transactionManager)

                .reader(excelStaffReader)
                .processor(staffExcelProcessor)
                .writer(excelStaffWriter)
                .faultTolerant()

                // ❌ Bỏ faultTolerant, skip, noSkip để không cho Spring Batch “nuốt lỗi”
                // Khi gặp exception → step FAIL ngay → rollback toàn bộ
                .transactionManager(transactionManager)

                // Logging trạng thái step
                .listener(new StepExecutionListener() {
                    @Override
                    public void beforeStep(StepExecution stepExecution) {
                        log.info("🚀 Step bắt đầu: {}", stepExecution.getStepName());
                    }

                    @Override
                    public ExitStatus afterStep(StepExecution stepExecution) {
                        if (!stepExecution.getFailureExceptions().isEmpty()) {
                            log.error("❌ Step thất bại — rollback toàn bộ import");
                            return stepExecution.getExitStatus();
                        } else {
                            if (stepExecution.getWriteCount() == 0) {
                                log.warn(
                                        "⚠️ Step hoàn thành nhưng không có bản ghi nào được ghi (file trống hoặc không có dữ liệu hợp lệ).");
                                return new ExitStatus("FAILED", "Không có dữ liệu hợp lệ để import.");
                            }
                            log.info("✅ Step thành công — toàn bộ nhân viên đã được import. Tổng số bản ghi: {}",
                                    stepExecution.getWriteCount());
                            return stepExecution.getExitStatus();
                        }
                    }
                })
                .build();
    }

    @Bean
    public Job saveStaffDataToDatabaseJob(
            @Qualifier("firstStepStaff") Step step,
            JobRepository jobRepository) {
        return new JobBuilder("Save-Data-Staff-To-Database-Job", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(step)
                .build();
    }

}
