package udpm.hn.server.infrastructure.job.classSubject.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@RestController
@RequestMapping(MappingConstants.API_ADMIN_CLASS_SUBJECT)
@Slf4j
public class ExcelClassSubjectController {

    private final udpm.hn.server.infrastructure.job.classSubject.upload.FileUploadService fileUploadService;
    private final udpm.hn.server.infrastructure.job.classSubject.service.Impl.ClassSubjectExcelRepository classSubjectExcelRepository;

    private static final String TEMPLATE_FILE_NAME = "template_import_lopmon.xlsx";
    private static final String XLSX_EXTENSION = "xlsx";
    private static final String SUCCESS_MESSAGE = "✅ Tải và xử lý file Excel thành công.";
    private static final String ERROR_MESSAGE = "❌ Lỗi: ";

    public ExcelClassSubjectController(
            @Qualifier("fileUploadServiceImpl") udpm.hn.server.infrastructure.job.classSubject.upload.FileUploadService fileUploadService,
            udpm.hn.server.infrastructure.job.classSubject.service.Impl.ClassSubjectExcelRepository classSubjectExcelRepository
    ) {
        this.fileUploadService = fileUploadService;
        this.classSubjectExcelRepository = classSubjectExcelRepository;
    }

    @GetMapping("/template")
    public ResponseEntity<?> downloadTemplate() throws IOException {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", TEMPLATE_FILE_NAME);

        ResponseObject<?> response = classSubjectExcelRepository.downloadTemplate();

        if (response.getData() instanceof ByteArrayInputStream) {
            return new ResponseEntity<>(
                    ((ByteArrayInputStream) response.getData()).readAllBytes(),
                    headers,
                    HttpStatus.OK
            );
        }

        return Helper.createResponseEntity(response);
    }

    @PostMapping("/file/upload")
    public ResponseEntity<?> uploadExcel(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(ERROR_MESSAGE + "File trống, vui lòng chọn file.");
            }

            if (!file.getOriginalFilename().toLowerCase().endsWith(".xlsx")) {
                return ResponseEntity.badRequest().body(ERROR_MESSAGE + "Chỉ chấp nhận định dạng .xlsx.");
            }

            fileUploadService.save(file.getInputStream());

            return ResponseEntity.ok(SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("❌ Lỗi xử lý file service: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ERROR_MESSAGE + e.getMessage());
        }
    }
}
