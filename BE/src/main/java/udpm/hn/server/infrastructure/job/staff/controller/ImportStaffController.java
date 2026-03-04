package udpm.hn.server.infrastructure.job.staff.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.ExitStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.infrastructure.job.staff.commonio.jobconfig.StaffJobLauncher;
import udpm.hn.server.infrastructure.job.staff.service.UploadStaffService;
import udpm.hn.server.infrastructure.job.staff.service.impl.DownloadStaffTemplate;
import udpm.hn.server.utils.Helper;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Optional;

@RestController
@Slf4j
@RequestMapping(MappingConstants.API_ADMIN_STAFF)
public class ImportStaffController {

    private final UploadStaffService storageService;

    private final DownloadStaffTemplate excelFileStaffService;

    private final StaffJobLauncher staffJobLauncher;

    private static final String TEMPLATE_FILE_NAME = "template_import_nhan_vien.xlsx";

    private static final String XLSX_EXTENSION = "xlsx";

    private static final String SUCCESS_MESSAGE = "Tải File Excel Thành Công: ";

    private static final String ERROR_MESSAGE = "Đã Xảy Ra Lỗi: ";

    public ImportStaffController(
            UploadStaffService storageService,
            DownloadStaffTemplate excelFileStaffService,
            StaffJobLauncher staffJobLauncher) {
        this.storageService = storageService;
        this.excelFileStaffService = excelFileStaffService;
        this.staffJobLauncher = staffJobLauncher;
    }

    @GetMapping("/template")
    public ResponseEntity<?> downloadTemplate() throws IOException {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", TEMPLATE_FILE_NAME);

        ResponseObject<?> response = excelFileStaffService.downloadTemplate();

        if (response.getData() instanceof ByteArrayInputStream) {
            return new ResponseEntity<>(
                    ((ByteArrayInputStream) response.getData()).readAllBytes(),
                    headers,
                    HttpStatus.OK);
        }

        return Helper.createResponseEntity(response);
    }

    // @PostMapping("/file/upload")
    // public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile
    // file) {
    // try {
    // log.info("Starting file upload for: {}", file.getOriginalFilename());
    //
    // Optional<String> extension =
    // storageService.getExtensionByStringHandling(file.getOriginalFilename()).getData();
    // log.info("File extension: {}", extension);
    //
    // if (extension.isEmpty() || !XLSX_EXTENSION.equalsIgnoreCase(extension.get()))
    // {
    // log.error("Invalid file extension: {}", extension);
    // return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body("File Không
    // Đúng Định Dạng");
    // }
    //
    // storageService.init();
    // String fileName = storageService.save(file);
    // log.info("File saved as: {}", fileName);
    //
    // staffJobLauncher.setStaffExcelFileName(fileName);
    // log.info("Set staff excel file name and starting task");
    // staffJobLauncher.startTask();
    // log.info("Task started successfully");
    //
    // String successMessage = SUCCESS_MESSAGE + file.getOriginalFilename();
    // log.info("Returning success message: {}", successMessage);
    // return ResponseEntity.status(HttpStatus.OK).body(successMessage);
    //
    // } catch (Exception e) {
    // log.error("Error uploading file: {} - Exception: {}",
    // file.getOriginalFilename(), e.getMessage(), e);
    // String errorMessage = ERROR_MESSAGE + file.getOriginalFilename() + ". Error:
    // " + e.getMessage();
    // return
    // ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(errorMessage);
    // }
    // }
    @PostMapping("/file/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            log.info("Starting file upload for: {}", file.getOriginalFilename());

            Optional<String> extension = storageService.getExtensionByStringHandling(file.getOriginalFilename())
                    .getData();
            log.info("File extension: {}", extension);

            if (extension.isEmpty() || !XLSX_EXTENSION.equalsIgnoreCase(extension.get())) {
                log.error("Invalid file extension: {}", extension);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("File Không Đúng Định Dạng");
            }

            storageService.init();
            String fileName = storageService.save(file);
            log.info("File saved as: {}", fileName);

            staffJobLauncher.setStaffExcelFileName(fileName);

            // Chạy job và nhận trạng thái
            ExitStatus status = staffJobLauncher.startTask();

            if (ExitStatus.COMPLETED.equals(status)) {
                String successMessage = SUCCESS_MESSAGE + file.getOriginalFilename();
                log.info("Import thành công: {}", successMessage);
                return ResponseEntity.ok(successMessage);
            } else {
                String errorMessage = ERROR_MESSAGE + file.getOriginalFilename() + ". Import thất bại. "
                        + (status.getExitDescription() != null ? status.getExitDescription() : "");
                log.error(errorMessage);
                return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(errorMessage);
            }

        } catch (Exception e) {
            log.error("Error uploading file: {} - Exception: {}", file.getOriginalFilename(), e.getMessage(), e);
            String errorMessage = ERROR_MESSAGE + file.getOriginalFilename() + ". Error: " + e.getMessage();
            return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(errorMessage);
        }
    }

}
