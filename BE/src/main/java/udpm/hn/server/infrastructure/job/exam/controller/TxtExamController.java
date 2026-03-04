package udpm.hn.server.infrastructure.job.exam.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.entity.Assignment;
import udpm.hn.server.entity.ClassSubject;
import udpm.hn.server.entity.ExamPaper;
import udpm.hn.server.entity.Student;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.infrastructure.job.exam.upload.FileUploadExam;
import udpm.hn.server.infrastructure.job.exam.service.FileDownloadExamService;
import udpm.hn.server.repository.ClassSubjectRepository;
import udpm.hn.server.repository.ExamPaperRepository;
import udpm.hn.server.repository.StudentRepository;
import udpm.hn.server.utils.SecurityUtils;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping(MappingConstants.API_MEMBER_EXAM)
@RequiredArgsConstructor
public class TxtExamController {

    private final FileDownloadExamService fileUploadExamService;
    private final FileUploadExam fileUploadExam;
    private final StudentRepository studentRepository;
    private final ExamPaperRepository examPaperRepository;
    private final ClassSubjectRepository classSubjectRepository;

    @GetMapping("/export/{examId}")
    public ResponseEntity<byte[]> exportExamQuestions(@PathVariable String examId) {
        String content = fileUploadExamService.exportExamQuestions(examId);

        byte[] fileBytes = content.getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=exam-" + examId + "-questions.txt")
                .contentType(MediaType.TEXT_PLAIN)
                .body(fileBytes);
    }

    @PostMapping("/upload")
    public ResponseEntity<Assignment> uploadAssignment(
            @RequestParam("file") MultipartFile file,
            @RequestParam("examPaperId") String examPaperId,
            @RequestParam("classSubjectId") String classSubjectId
    ) {
        String currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException("User not logged in");
        }

        Student student = studentRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        ExamPaper examPaper = examPaperRepository.findById(examPaperId)
                .orElseThrow(() -> new RuntimeException("ExamPaper not found"));

        ClassSubject classSubject = classSubjectRepository.findById(classSubjectId)
                .orElseThrow(() -> new RuntimeException("ClassSubject not found"));

        Assignment assignment = fileUploadExam.uploadFile(file, student, examPaper, classSubject);
        return ResponseEntity.ok(assignment);
    }
}
