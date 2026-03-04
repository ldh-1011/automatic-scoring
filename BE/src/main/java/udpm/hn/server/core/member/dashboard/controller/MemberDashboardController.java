package udpm.hn.server.core.member.dashboard.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import udpm.hn.server.core.member.dashboard.service.MemberDashboardService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.SecurityUtils;
import udpm.hn.server.utils.UserContextHelper;
import udpm.hn.server.core.common.base.ResponseObject;
import org.springframework.http.HttpStatus;
import java.util.HashMap;
import java.util.Map;
import udpm.hn.server.infrastructure.security.repository.StudentAuthRepository;
import udpm.hn.server.entity.Student;
import java.util.Optional;

@RestController
@RequestMapping(MappingConstants.API_MEMBER_DASHBOARD)
@RequiredArgsConstructor
public class MemberDashboardController {

    private final MemberDashboardService memberDashboardService;
    private final UserContextHelper userContextHelper;
    private final StudentAuthRepository studentAuthRepository;

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        // Dùng UserContextHelper thay vì SecurityUtils vì nó lấy trực tiếp từ token
        String studentId = userContextHelper.getCurrentUserId();
        System.out.println("DEBUG - studentId từ UserContextHelper: " + studentId);
        return Helper.createResponseEntity(memberDashboardService.getOverviewStats(studentId));
    }

    @GetMapping("/classes")
    public ResponseEntity<?> getClasses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        String studentId = userContextHelper.getCurrentUserId();
        return Helper.createResponseEntity(
                memberDashboardService.getAllClasses(studentId,
                        org.springframework.data.domain.PageRequest.of(page, size)));
    }

    @GetMapping("/classes/joined")
    public ResponseEntity<?> getJoinedClasses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        String studentId = userContextHelper.getCurrentUserId();
        return Helper.createResponseEntity(
                memberDashboardService.getJoinedClasses(studentId, page, size));
    }

    @PostMapping("/classes/{id}/join")
    public ResponseEntity<?> joinClass(@PathVariable("id") String classSubjectId) {
        String studentId = userContextHelper.getCurrentUserId();
        return Helper.createResponseEntity(
                memberDashboardService.joinClass(studentId, classSubjectId));
    }

    @GetMapping("/classes/{id}")
    public ResponseEntity<?> getClassDetail(@PathVariable("id") String classSubjectId) {
        return Helper.createResponseEntity(memberDashboardService.getClassDetail(classSubjectId));
    }

    @GetMapping("/classes/{id}/assignments")
    public ResponseEntity<?> getClassAssignments(@PathVariable("id") String classSubjectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "200") int size) {
        String studentId = userContextHelper.getCurrentUserId();
        return Helper.createResponseEntity(
                memberDashboardService.getAssignmentsByClass(studentId, classSubjectId, page, size));
    }

    @GetMapping("/debug")
    public ResponseEntity<?> debug() {
        String studentId = userContextHelper.getCurrentUserId();
        String userEmail = userContextHelper.getCurrentUserEmail();

        Map<String, Object> debugInfo = new HashMap<>();
        debugInfo.put("studentId", studentId);
        debugInfo.put("userEmail", userEmail);

        // Tìm student bằng email
        Optional<Student> studentByEmail = studentAuthRepository.findByEmail(userEmail);
        if (studentByEmail.isPresent()) {
            Student student = studentByEmail.get();
            debugInfo.put("studentFoundByEmail", true);
            debugInfo.put("studentIdFromEmail", student.getId());
            debugInfo.put("studentName", student.getName());
            debugInfo.put("studentCode", student.getCode());
        } else {
            debugInfo.put("studentFoundByEmail", false);
        }

        return Helper.createResponseEntity(new ResponseObject<>(
                debugInfo,
                HttpStatus.OK,
                "Debug info"));
    }

    @GetMapping("/classes/semesters")
    public ResponseEntity<?> getSemesters() {
        return Helper.createResponseEntity(memberDashboardService.getSemesters());
    }
}
