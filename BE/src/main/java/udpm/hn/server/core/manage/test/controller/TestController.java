package udpm.hn.server.core.manage.test.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.manage.test.model.request.ExamAnswerRequest;
import udpm.hn.server.core.manage.test.model.request.TestClassSubjectRequest;
import udpm.hn.server.core.manage.test.model.request.TestExamPaperRequest;
import udpm.hn.server.core.manage.test.service.TestService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.SecurityUtils;

@RestController("manageTestController")
@RequestMapping(MappingConstants.API_MANAGE_TEST)
@RequiredArgsConstructor
public class TestController {

    private final TestService testService;

    @GetMapping
    public ResponseEntity<?> findAll(@ModelAttribute TestClassSubjectRequest request) {
        String staffId = SecurityUtils.getCurrentUserId();
        return Helper.createResponseEntity(
                testService.getAllClassSubjectAndStaff(staffId, request));
    }

    @GetMapping("/exam-answer")
    public ResponseEntity<?> findExamAnswer(String examAnswerId, @ModelAttribute ExamAnswerRequest request) {
        return Helper.createResponseEntity(testService.findByExamAnswerAndExamPaperId(examAnswerId, request));
    }

    @PutMapping("/{classSubjectId}/change-status")
    public ResponseEntity<?> changeStatus(@PathVariable String classSubjectId) {
        return Helper.createResponseEntity(testService.changeClassSubjectStatus(classSubjectId));
    }

    @GetMapping("/exam-paper")
    public ResponseEntity<?> getAllExamPaper(@ModelAttribute TestExamPaperRequest examPaperRequest) {
        String staffId = SecurityUtils.getCurrentUserId();
        return Helper.createResponseEntity(
                testService.finAllExamPaper(staffId, examPaperRequest));
    }

    @PostMapping("/add")
    public ResponseEntity<?> create(@Valid @RequestBody TestExamPaperRequest request) {
        return Helper.createResponseEntity(testService.createExamPaper(request));
    }

    @PutMapping("/update/{examPaperId}")
    public ResponseEntity<?> update(@PathVariable("examPaperId") String examId,
            @Valid @RequestBody TestExamPaperRequest request) {
        return Helper.createResponseEntity(testService.updateExamPaper(examId, request));
    }

    @GetMapping("/{examId}/detail")
    public ResponseEntity<?> getExamDetail(
            @PathVariable String examId,
            @RequestParam String staffId,
            @RequestParam String classSubjectId) {
        return Helper.createResponseEntity(
                testService.getExamDetail(examId, staffId, classSubjectId));
    }

    @PutMapping("/exam-paper/{examId}/change-status")
    public ResponseEntity<?> changeExamStatus(@PathVariable String examId) {
        return Helper.createResponseEntity(testService.changeExamStatus(examId));
    }
}
