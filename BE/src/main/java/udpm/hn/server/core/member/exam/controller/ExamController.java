package udpm.hn.server.core.member.exam.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.member.exam.model.request.StudentClassSubjectRequest;
import udpm.hn.server.core.member.exam.service.ExamService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.SecurityUtils;
import udpm.hn.server.utils.UserContextHelper;

@RestController
@RequestMapping(MappingConstants.API_MEMBER_EXAM)
@RequiredArgsConstructor
public class ExamController {
    private final ExamService examService;
    private final UserContextHelper userContextHelper;

    @GetMapping("/my_class")
    public ResponseEntity<?> getAllMyClass(StudentClassSubjectRequest request) {
        String studentId = userContextHelper.getCurrentUserId();
        System.out.println("DEBUG - studentId trong ExamController: " + studentId);

        return Helper.createResponseEntity(examService.getAllStudentClassSubjects(request, studentId));
    }

    @GetMapping("/assignment/{examId}/details")
    public ResponseEntity<?> getAssignmentDetails(@PathVariable String examId) {
        return Helper.createResponseEntity(examService.getAllAssignmentDetail(examId));
    }
}
