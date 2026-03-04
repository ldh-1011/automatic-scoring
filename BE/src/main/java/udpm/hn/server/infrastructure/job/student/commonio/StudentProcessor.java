package udpm.hn.server.infrastructure.job.student.commonio;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.scope.context.StepSynchronizationManager;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import udpm.hn.server.entity.*;
import udpm.hn.server.infrastructure.config.global.GlobalVariables;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.job.student.model.request.StudentExcelRequest;
import udpm.hn.server.infrastructure.job.student.repository.StudentDFExcelRepository;
import udpm.hn.server.infrastructure.job.student.repository.StudentExcelRepository;
import udpm.hn.server.infrastructure.job.student.repository.StudentMFExcelRepository;
import udpm.hn.server.infrastructure.job.student.repository.StudentMajorFacilityExcelRepository;
import udpm.hn.server.infrastructure.job.student.service.impl.HistoryImportStudentService;
import udpm.hn.server.repository.*;
import udpm.hn.server.utils.ValidationUtil;

import java.util.List;
import java.util.Optional;

@Component
@Slf4j
public class StudentProcessor implements ItemProcessor<StudentExcelRequest, Student> {

    @Setter(onMethod_ = { @Autowired })
    private StudentExcelRepository studentExcelRepository;

    @Setter(onMethod_ = { @Autowired })
    private MajorFacilityRepository majorFacilityRepository;

    @Setter(onMethod_ = { @Autowired })
    private StudentMajorFacilityExcelRepository studentMajorFacilityExcelRepository;

    @Setter(onMethod_ = { @Autowired })
    private MajorRepository majorRepository;

    @Setter(onMethod_ = { @Autowired })
    private DepartmentRepository departmentRepository;

    @Setter(onMethod_ = { @Autowired })
    private FacilityRepository facilityRepository;

    @Setter(onMethod_ = { @Autowired })
    StudentDFExcelRepository studentDFExcelRepository;

    @Setter(onMethod_ = { @Autowired })
    StudentMFExcelRepository studentMFExcelRepository;

    @Setter(onMethod_ = { @Autowired })
    private GlobalVariables globalVariables;

    @Setter(onMethod_ = { @Autowired })
    private CsvHistoryWriter csvHistoryWriter;

    @Setter(onMethod_ = { @Autowired })
    private ValidationUtil validationUtil;

    @Setter(onMethod_ = { @Autowired })
    private HistoryImportStudentService historyImportService;

    private String importUserId;
    private String importUserEmail;

    public void setImportUserId(String importUserId) {
        this.importUserId = importUserId;
    }

    public void setImportUserEmail(String importUserEmail) {
        this.importUserEmail = importUserEmail;
    }

    private void markHasErrorInStepContext() {
        var stepContext = StepSynchronizationManager.getContext();
        if (stepContext != null) {
            stepContext.getStepExecution()
                    .getExecutionContext()
                    .put("HAS_IMPORT_ERROR", true);
        }
    }

    private void saveMessageToDatabase(String record, String message) {
        String fullMessage = record + " - " + message;
        log.info("Saving message to database: " + fullMessage);

        try {
            historyImportService.saveHistory(fullMessage, importUserId, importUserEmail);
            log.info("Successfully saved message to database: " + fullMessage);
        } catch (Exception e) {
            log.error("Error saving history message: " + fullMessage, e);
        }
    }

    @Override
    public Student process(StudentExcelRequest item) throws Exception {

        if (item.getEmail().isEmpty()) {
            saveMessageToDatabase(item.getCode() + " - " + item.getName(), "Email không được để trống");
            csvHistoryWriter.writeHistory(item.getCode() + " - " + item.getName(), "Email không được để trống");
            markHasErrorInStepContext();
            return null;
        }

        if (item.getName().isEmpty()) {
            saveMessageToDatabase(item.getCode() + " - " + item.getName(), "Họ tên sinh viên không được để trống");
            csvHistoryWriter.writeHistory(item.getCode() + " - " + item.getName(),
                    "Họ tên sinh viên không được để trống");
            markHasErrorInStepContext();
            return null;
        }

        if (item.getCode().isEmpty()) {
            saveMessageToDatabase(item.getCode() + " - " + item.getName(), "Mã sinh viên không được để trống");
            csvHistoryWriter.writeHistory(item.getCode() + " - " + item.getName(), "Mã sinh viên không được để trống");
            markHasErrorInStepContext();
            return null;
        }

        List<Student> optionalStudent = studentExcelRepository.findByCode(item.getCode());
        if (!optionalStudent.isEmpty()) {
            saveMessageToDatabase(item.getCode() + " - " + item.getEmail(), "Đã có sinh viên với mã này");
            csvHistoryWriter.writeHistory(item.getCode() + " - " + item.getEmail(), "Đã có sinh viên với mã này");
            markHasErrorInStepContext();
            return null;
        }

        List<Student> optionalStudentCheckEmail = studentExcelRepository.findByEmail(item.getEmail());
        if (!optionalStudentCheckEmail.isEmpty()) {
            saveMessageToDatabase(item.getCode() + " - " + item.getEmail(), "Đã có sinh viên với email này");
            csvHistoryWriter.writeHistory(item.getCode() + " - " + item.getEmail(), "Đã có sinh viên với email này");
            markHasErrorInStepContext();
            return null;
        }

        if (!validationUtil.isValidEmailExcel(item.getEmail())) {
            saveMessageToDatabase(item.getCode() + " - " + item.getEmail(), "Email không đúng định dạng");
            csvHistoryWriter.writeHistory(item.getCode() + " - " + item.getEmail(), "Email không đúng định dạng");
            markHasErrorInStepContext();
            return null;
        }

        // Check if optional fields are missing
        boolean missingMajor = item.getMajor() == null || item.getMajor().trim().isEmpty();
        boolean missingDepartment = item.getDepartment() == null || item.getDepartment().trim().isEmpty();
        boolean missingFacility = item.getFacility() == null || item.getFacility().trim().isEmpty();

        if (missingMajor || missingDepartment || missingFacility) {
            Student student = new Student();
            student.setCode(item.getCode());
            student.setName(item.getName());
            student.setEmail(item.getEmail());
            student.setStatus(EntityStatus.ACTIVE);
            return student;
        }

        // All fields provided - perform lookup
        Optional<Facility> optionalFacility = facilityRepository.findAll().stream()
                .filter(f -> f.getName() != null && f.getName().trim().equalsIgnoreCase(item.getFacility().trim()))
                .findFirst();
        if (optionalFacility.isEmpty()) {
            saveMessageToDatabase(item.getCode() + " - " + item.getFacility(), "Không tìm thấy cơ sở này");
            csvHistoryWriter.writeHistory(item.getCode() + " - " + item.getFacility(), "Không tìm thấy cơ sở này");
            log.info("Ko tìm thấy facility");
            return null;
        }

        Optional<Department> optionalDepartment = departmentRepository.findAll().stream()
                .filter(d -> d.getName() != null && d.getName().trim().equalsIgnoreCase(item.getDepartment().trim()))
                .findFirst();
        if (optionalDepartment.isEmpty()) {
            saveMessageToDatabase(item.getCode() + " - " + item.getDepartment(), "Không tìm thấy bộ môn này");
            csvHistoryWriter.writeHistory(item.getCode() + " - " + item.getDepartment(), "Không tìm thấy bộ môn này");
            log.info("Ko tìm thấy bộ môn");
            return null;
        }

        Optional<Major> optionalMajor = majorRepository.findAll().stream()
                .filter(m -> m.getName() != null && m.getName().trim().equalsIgnoreCase(item.getMajor().trim()))
                .findFirst();
        if (optionalMajor.isEmpty()) {
            saveMessageToDatabase(item.getCode() + " - " + item.getDepartment(), "Không tìm thấy chuyên ngành  này");
            csvHistoryWriter.writeHistory(item.getCode() + " - " + item.getDepartment(),
                    "Không tìm thấy chuyên ngành  này");
            return null;
        }

        Optional<DepartmentFacility> optionalDepartmentFacility = studentDFExcelRepository
                .findDepartmentFacilityByFacility_IdAndDepartment_Id(optionalFacility.get().getId(),
                        optionalDepartment.get().getId());
        if (optionalDepartmentFacility.isEmpty()) {
            log.info("Ko tìm thấy bộ môn theo cơ sở");
            saveMessageToDatabase(item.getCode() + " - " + item.getName(), "Không tìm thấy bộ môn theo cơ sở");
            csvHistoryWriter.writeHistory(item.getCode() + " - " + item.getName(), "Không tìm thấy bộ môn theo cơ sở");
            return null;
        }

        Optional<MajorFacility> optionalMajorFacility = studentMajorFacilityExcelRepository
                .findByMajorAndDepartmentFacility(optionalMajor.get(), optionalDepartmentFacility.get());
        if (optionalMajorFacility.isEmpty()) {
            saveMessageToDatabase(item.getCode() + " - " + item.getEmail(), "Không tìm thấy chuyên ngành cơ sở này");
            csvHistoryWriter.writeHistory(item.getCode() + " - " + item.getEmail(),
                    "Không tìm thấy chuyên ngành cơ sở này");
            return null;
        }

        Student student = new Student();
        student.setCode(item.getCode());
        student.setName(item.getName());
        student.setEmail(item.getEmail());
        student.setStatus(EntityStatus.ACTIVE);
        student.setMajorFacility(optionalMajorFacility.get());

        saveMessageToDatabase(item.getCode() + " - " + item.getName(), "Import thành công");
        csvHistoryWriter.writeHistory(item.getCode() + " - " + item.getName(), "Import thành công");

        return student;
    }

}
