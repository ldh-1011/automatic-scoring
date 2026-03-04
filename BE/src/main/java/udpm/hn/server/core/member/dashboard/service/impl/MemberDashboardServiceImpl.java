package udpm.hn.server.core.member.dashboard.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.member.dashboard.service.MemberDashboardService;
import udpm.hn.server.core.member.exam.model.response.StudentClassSubjectResponse;
import udpm.hn.server.core.member.exam.repository.ClassSubjectStudentRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.*;

import udpm.hn.server.core.member.dashboard.repository.MemberClassRepository;
import udpm.hn.server.repository.StudentRepository;
import udpm.hn.server.repository.ClassSubjectRepository;
import udpm.hn.server.repository.StudentClassSubjectRepository;
import udpm.hn.server.entity.StudentClassSubject;
import udpm.hn.server.entity.Student;
import udpm.hn.server.entity.ClassSubject;
import udpm.hn.server.core.member.dashboard.model.response.MemberClassDetailResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberDashboardServiceImpl implements MemberDashboardService {

    private final ClassSubjectStudentRepository classSubjectStudentRepository;
    private final MemberClassRepository memberClassRepository;
    private final StudentRepository studentRepository;
    private final ClassSubjectRepository classSubjectRepository;
    private final StudentClassSubjectRepository studentClassSubjectRepository;

    @Override
    public ResponseObject<?> getOverviewStats(String studentId) {
        // Debug: log studentId để kiểm tra
        System.out.println("DEBUG - studentId trong dashboard: " + studentId);

        if (studentId == null) {
            return new ResponseObject<>(
                    Map.of("error", "StudentId is null"),
                    HttpStatus.BAD_REQUEST,
                    "Không thể lấy thông tin student");
        }

        // Lấy dữ liệu đủ lớn để thống kê (không cần phân trang UI ở đây)
        var page = classSubjectStudentRepository.findClassInfoByStudentIdAndExamPaper(
                studentId,
                null, null, null, null, null,
                PageRequest.of(0, 2000));

        List<StudentClassSubjectResponse> items = page.getContent();

        // Debug: log số lượng items tìm được
        System.out.println("DEBUG - Số lượng items tìm được: " + items.size());
        if (!items.isEmpty()) {
            System.out.println("DEBUG - Item đầu tiên: " + items.get(0).getClassSubjectId() + " - "
                    + items.get(0).getSubjectCode());
        }

        // Đếm thống kê bài thi
        int totalAssignments = items.size();
        int notSubmitted = 0;
        int submitted = 0;
        int passed = 0;
        int failed = 0;

        Map<String, List<StudentClassSubjectResponse>> byClass = new HashMap<>();

        for (StudentClassSubjectResponse it : items) {
            boolean isSubmitted = it.getSubmissionDate() != null;
            if (isSubmitted) {
                submitted++;
                if (it.getScore() != null) {
                    if (it.getScore() >= 5)
                        passed++;
                    else
                        failed++;
                }
            } else {
                notSubmitted++;
            }

            byClass.computeIfAbsent(it.getClassSubjectId(), k -> new ArrayList<>()).add(it);
        }

        // Thống kê lớp học theo logic FE
        int allClasses = byClass.size();
        int notStarted = 0;
        int inProgress = 0;
        int finished = 0;
        int closed = 0;

        for (var entry : byClass.entrySet()) {
            var rows = entry.getValue();
            boolean hasAnyExam = rows.stream().anyMatch(r -> r.getExamId() != null && !r.getExamId().isBlank());
            boolean allSubmitted = !rows.isEmpty() && rows.stream().allMatch(r -> r.getSubmissionDate() != null);
            boolean anyNotSubmitted = rows.stream()
                    .anyMatch(r -> r.getSubmissionDate() == null && r.getExamId() != null);

            if (!hasAnyExam)
                notStarted++;
            else if (allSubmitted)
                finished++;
            else if (anyNotSubmitted)
                inProgress++;
            else
                inProgress++;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("classes", Map.of(
                "total", allClasses,
                "notStarted", notStarted,
                "inProgress", inProgress,
                "finished", finished,
                "closed", closed));

        payload.put("assignments", Map.of(
                "total", totalAssignments,
                "notSubmitted", notSubmitted,
                "submitted", submitted,
                "passed", passed,
                "failed", failed));

        return new ResponseObject<>(payload, HttpStatus.OK, "Lấy thống kê dashboard thành công");
    }

    @Override
    public ResponseObject<?> getAllClasses(String studentId, Pageable pageable) {
        // Check if the user is a student
        Optional<Student> stOpt = studentRepository.findById(studentId);

        if (stOpt.isEmpty()) {
            // If not a student, this is a staff member - return all classes
            var page = memberClassRepository.listAllClasses(pageable);
            return new ResponseObject<>(page, HttpStatus.OK, "Lấy danh sách lớp học thành công");
        } else {
            // For students, return only available classes (not joined yet)
            var page = memberClassRepository.listAvailableClasses(studentId, pageable);
            return new ResponseObject<>(page, HttpStatus.OK, "Lấy danh sách lớp học thành công");
        }
    }

    @Override
    public ResponseObject<?> joinClass(String userId, String classSubjectId) {
        if (userId == null) {
            return new ResponseObject<>(Map.of("error", "User ID is null"), HttpStatus.BAD_REQUEST,
                    "Không thể xác định người dùng");
        }

        // Check if the user is a student
        Optional<Student> stOpt = studentRepository.findById(userId);

        if (stOpt.isEmpty()) {
            // If not a student, this is a staff member
            // For staff members, just verify the class exists and return success
            if (classSubjectRepository.existsById(classSubjectId)) {
                return new ResponseObject<>(Map.of("joined", true), HttpStatus.OK,
                        "Truy cập lớp học thành công (tài khoản giảng viên)");
            }
            return new ResponseObject<>(Map.of("error", "Class not found"), HttpStatus.NOT_FOUND,
                    "Không tìm thấy lớp học");
        }

        // For students, check and add to class if not already added
        Optional<ClassSubject> csOpt = classSubjectRepository.findById(classSubjectId);
        if (csOpt.isEmpty()) {
            return new ResponseObject<>(Map.of("error", "Class not found"), HttpStatus.NOT_FOUND,
                    "Không tìm thấy lớp học");
        }

        Student student = stOpt.get();
        boolean exists = studentClassSubjectRepository.existsByStudentAndClassSubject(student, csOpt.get());
        if (exists) {
            return new ResponseObject<>(Map.of("error", "Already joined"), HttpStatus.BAD_REQUEST,
                    "Bạn đã tham gia lớp học này rồi");
        }

        StudentClassSubject scs = new StudentClassSubject();
        scs.setStudent(student);
        scs.setClassSubject(csOpt.get());
        studentClassSubjectRepository.save(scs);
        return new ResponseObject<>(Map.of("joined", true), HttpStatus.OK, "Tham gia lớp học thành công");
    }

    @Override
    public ResponseObject<?> getClassDetail(String classSubjectId) {
        MemberClassDetailResponse detail = memberClassRepository.getDetailById(classSubjectId);
        if (detail == null) {
            return new ResponseObject<>(Map.of("error", "Not found"), HttpStatus.NOT_FOUND, "Không tìm thấy lớp học");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("id", detail.getId());
        data.put("classCode", detail.getClassCode());
        data.put("className", detail.getSubjectCode() + " - " + detail.getSubjectName());
        data.put("teacher", detail.getStaffName());
        data.put("block", detail.getBlockName());
        data.put("facility", detail.getFacilityName());
        data.put("semester", detail.getSemesterName());
        data.put("year", detail.getYear());
        data.put("shift", detail.getStudy());
        data.put("day", detail.getDay());
        data.put("status", detail.getStatus()); // 0 = active, 1 = ended
        return new ResponseObject<>(data, HttpStatus.OK, "Lấy chi tiết lớp học thành công");
    }

    @Override
    public ResponseObject<?> getAssignmentsByClass(String studentId, String classSubjectId, int page, int size) {
        var result = classSubjectStudentRepository.findAssignmentsByStudentAndClass(
                studentId, classSubjectId, PageRequest.of(page, size));
        return new ResponseObject<>(result, HttpStatus.OK, "Lấy danh sách bài tập theo lớp thành công");
    }

    @Override
    public ResponseObject<?> getJoinedClasses(String studentId, int page, int size) {
        if (studentId == null) {
            return new ResponseObject<>(Map.of("error", "Student ID is required"),
                    HttpStatus.BAD_REQUEST, "Thiếu thông tin sinh viên");
        }

        try {
            // Check if the user is a student
            Optional<Student> stOpt = studentRepository.findById(studentId);

            if (stOpt.isEmpty()) {
                // If not a student, this is a staff member - return empty list
                Map<String, Object> emptyResult = new HashMap<>();
                emptyResult.put("content", new ArrayList<>());
                emptyResult.put("totalElements", 0);
                emptyResult.put("totalPages", 0);
                emptyResult.put("size", size);
                emptyResult.put("number", page);
                emptyResult.put("first", true);
                emptyResult.put("last", true);
                emptyResult.put("numberOfElements", 0);

                return new ResponseObject<>(emptyResult, HttpStatus.OK, "Lấy danh sách lớp học đã tham gia thành công");
            } else {
                // For students, return joined classes
                var pageable = PageRequest.of(page, size);
                var result = memberClassRepository.listJoinedClasses(studentId, pageable);
                return new ResponseObject<>(result, HttpStatus.OK, "Lấy danh sách lớp học đã tham gia thành công");
            }
        } catch (Exception e) {
            log.error("Error fetching joined classes", e);
            return new ResponseObject<>(Map.of("error", e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi khi lấy danh sách lớp học");
        }
    }

    @Override
    public ResponseObject<?> getSemesters() {
        try {
            List<String> semesters = memberClassRepository.getSemesters();
            return new ResponseObject<>(semesters, HttpStatus.OK, "Lấy danh sách học kỳ thành công");
        } catch (Exception e) {
            log.error("Error fetching semesters", e);
            return new ResponseObject<>(null, HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi khi lấy danh sách học kỳ");
        }
    }
}
