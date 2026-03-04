package udpm.hn.server.infrastructure.job.test.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.infrastructure.job.test.service.ExcelFileExamAnswerService;
import udpm.hn.server.infrastructure.job.test.upload.UploadFileExamAnswerService;

import java.io.IOException;

@RestController
@RequestMapping(MappingConstants.API_MANAGE_TEST)
@RequiredArgsConstructor
public class ExcelTestController {

    private final ExcelFileExamAnswerService excelFileExamAnswerService;

    private final UploadFileExamAnswerService uploadFileExamAnswerService;

    @GetMapping("/{examCode}/template")
    public void downloadTemplate(
            @PathVariable String examCode,
            HttpServletResponse response
    ) throws IOException {
        excelFileExamAnswerService.downloadTemplate(examCode, response);
    }

    @PostMapping("/upload/{examId}")
    public ResponseEntity<?> uploadExamAnswers(
            @PathVariable String examId,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            uploadFileExamAnswerService.uploadAnswers(file, examId);
            return ResponseEntity.ok("Upload đáp án thành công cho examId=" + examId);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi upload file: " + e.getMessage());
        }
    }

}
