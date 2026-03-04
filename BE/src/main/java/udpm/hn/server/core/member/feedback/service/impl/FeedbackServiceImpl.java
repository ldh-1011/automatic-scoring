package udpm.hn.server.core.member.feedback.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import java.time.ZoneOffset;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.member.feedback.model.request.CreateFeedbackRequest;
import udpm.hn.server.core.member.feedback.model.response.FeedbackResponse;
import udpm.hn.server.core.member.feedback.service.FeedbackService;
import udpm.hn.server.entity.Assignment;
import udpm.hn.server.entity.Feedback;
import udpm.hn.server.entity.Staff;
import udpm.hn.server.entity.Student;
import udpm.hn.server.repository.AssignmentRepository;
import udpm.hn.server.repository.FeedbackRepository;
import udpm.hn.server.repository.StaffRepository;
import udpm.hn.server.repository.StudentRepository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final AssignmentRepository assignmentRepository;
    private final StudentRepository studentRepository;
    private final StaffRepository staffRepository;

    @Override
    public ResponseObject<?> getSubmittedAssignments(String studentId) {
        if (studentId == null) {
            return new ResponseObject<>(Map.of("error", "Student ID is required"), 
                HttpStatus.BAD_REQUEST, "Thiếu thông tin sinh viên");
        }

        try {
            // Get all submitted assignments with scores for the student
            List<Assignment> assignments = assignmentRepository.findByStudentIdAndSubmittedAtIsNotNullAndScoreIsNotNull(studentId);
            
            List<Map<String, Object>> result = assignments.stream().map(assignment -> {
                Map<String, Object> item = new HashMap<>();
                item.put("assignmentId", assignment.getId());
                item.put("subjectName", assignment.getClassSubject().getSubject().getName());
                item.put("subjectCode", assignment.getClassSubject().getSubject().getSubjectCode());
                item.put("className", assignment.getClassSubject().getClassSubjectCode());
                item.put("examPaperCode", assignment.getExamPaper().getExamPaperType());
                item.put("examDate", assignment.getExamPaper().getExamPaperCreatedDate());
                item.put("currentScore", assignment.getScore());
                item.put("submittedAt", assignment.getSubmittedAt());
                item.put("examType", "Thi cuối kỳ"); // Default, can be made dynamic
                
                // Check if feedback already exists
                boolean hasFeedback = feedbackRepository.existsByStudentIdAndAssignmentId(studentId, assignment.getId());
                item.put("hasFeedback", hasFeedback);
                
                return item;
            }).collect(Collectors.toList());

            return new ResponseObject<>(result, HttpStatus.OK, "Lấy danh sách bài thi đã nộp thành công");
        } catch (Exception e) {
            log.error("Error fetching submitted assignments", e);
            return new ResponseObject<>(Map.of("error", e.getMessage()), 
                HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi khi lấy danh sách bài thi");
        }
    }

    @Override
    public ResponseObject<?> getFeedbackHistory(String studentId, Pageable pageable) {
        if (studentId == null) {
            return new ResponseObject<>(Map.of("error", "Student ID is required"), 
                HttpStatus.BAD_REQUEST, "Thiếu thông tin sinh viên");
        }

        try {
            Page<Feedback> feedbackPage = feedbackRepository.findByStudentIdOrderBySubmittedAtDesc(studentId, pageable);
            
            List<FeedbackResponse> feedbackResponses = feedbackPage.getContent().stream()
                .map(this::mapToFeedbackResponse)
                .collect(Collectors.toList());

            Map<String, Object> result = new HashMap<>();
            result.put("content", feedbackResponses);
            result.put("totalElements", feedbackPage.getTotalElements());
            result.put("totalPages", feedbackPage.getTotalPages());
            result.put("currentPage", feedbackPage.getNumber());
            result.put("size", feedbackPage.getSize());

            return new ResponseObject<>(result, HttpStatus.OK, "Lấy lịch sử phản hồi thành công");
        } catch (Exception e) {
            log.error("Error fetching feedback history", e);
            return new ResponseObject<>(Map.of("error", e.getMessage()), 
                HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi khi lấy lịch sử phản hồi");
        }
    }

    @Override
    public ResponseObject<?> createFeedback(String studentId, CreateFeedbackRequest request) {
        if (studentId == null) {
            return new ResponseObject<>(Map.of("error", "Student ID is required"), 
                HttpStatus.BAD_REQUEST, "Thiếu thông tin sinh viên");
        }

        try {
            // Check if student exists
            Optional<Student> studentOpt = studentRepository.findById(studentId);
            if (studentOpt.isEmpty()) {
                return new ResponseObject<>(Map.of("error", "Student not found"),
                    HttpStatus.NOT_FOUND, "Không tìm thấy sinh viên");
            }

            // Check if assignment exists and belongs to student
            Optional<Assignment> assignmentOpt = assignmentRepository.findById(request.getAssignmentId());
            if (assignmentOpt.isEmpty()) {
                return new ResponseObject<>(Map.of("error", "Assignment not found"),
                    HttpStatus.NOT_FOUND, "Không tìm thấy bài thi");
            }

            Assignment assignment = assignmentOpt.get();
            if (!assignment.getStudent().getId().equals(studentId)) {
                return new ResponseObject<>(Map.of("error", "Unauthorized"),
                    HttpStatus.FORBIDDEN, "Bạn không có quyền truy cập bài thi này");
            }

            // Check if assignment has score
            if (assignment.getScore() == null) {
                return new ResponseObject<>(Map.of("error", "No score available"),
                    HttpStatus.BAD_REQUEST, "Bài thi chưa có điểm số");
            }
            Staff staff = assignment.getExamPaper().getStaff();

            // Check if feedback already exists
            if (feedbackRepository.existsByStudentIdAndAssignmentId(studentId, request.getAssignmentId())) {
                return new ResponseObject<>(Map.of("error", "Feedback already exists"),
                    HttpStatus.BAD_REQUEST, "Đã có yêu cầu phúc khảo cho bài thi này");
            }


            // Create feedback
            Feedback feedback = Feedback.builder()
                    .staff(staff)
                .feedbackType(request.getFeedbackType())
                .reason(request.getReason())
                .specificQuestions(request.getSpecificQuestions())
                .attachmentUrl(request.getAttachmentUrl())
                .feedbackStatus(Feedback.FeedbackStatus.PENDING)
                .submittedAt(LocalDateTime.now())
                .student(studentOpt.get())
                .assignment(assignment)
                .build();

            feedbackRepository.save(feedback);

            return new ResponseObject<>(Map.of("feedbackId", feedback.getId()),
                HttpStatus.CREATED, "Gửi yêu cầu phúc khảo thành công");
        } catch (Exception e) {
            log.error("Error creating feedback", e);
            return new ResponseObject<>(Map.of("error", e.getMessage()), 
                HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi khi gửi yêu cầu phúc khảo");
        }
    }

    @Override
    public ResponseObject<?> getFeedbackDetail(String studentId, String feedbackId) {
        if (studentId == null || feedbackId == null) {
            return new ResponseObject<>(Map.of("error", "Student ID and Feedback ID are required"), 
                HttpStatus.BAD_REQUEST, "Thiếu thông tin sinh viên hoặc phản hồi");
        }

        try {
            Optional<Feedback> feedbackOpt = feedbackRepository.findById(feedbackId);
            if (feedbackOpt.isEmpty()) {
                return new ResponseObject<>(Map.of("error", "Feedback not found"), 
                    HttpStatus.NOT_FOUND, "Không tìm thấy phản hồi");
            }

            Feedback feedback = feedbackOpt.get();
            if (!feedback.getStudent().getId().equals(studentId)) {
                return new ResponseObject<>(Map.of("error", "Unauthorized"), 
                    HttpStatus.FORBIDDEN, "Bạn không có quyền truy cập phản hồi này");
            }

            FeedbackResponse response = mapToFeedbackResponse(feedback);
            return new ResponseObject<>(response, HttpStatus.OK, "Lấy chi tiết phản hồi thành công");
        } catch (Exception e) {
            log.error("Error fetching feedback detail", e);
            return new ResponseObject<>(Map.of("error", e.getMessage()), 
                HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi khi lấy chi tiết phản hồi");
        }
    }

    private FeedbackResponse mapToFeedbackResponse(Feedback feedback) {
        Assignment assignment = feedback.getAssignment();
        
        return FeedbackResponse.builder()
            .id(feedback.getId())
            .subjectName(assignment.getClassSubject().getSubject().getName())
            .subjectCode(assignment.getClassSubject().getSubject().getSubjectCode())
            .className(assignment.getClassSubject().getClassSubjectCode())
            .examPaperCode(assignment.getExamPaper().getExamPaperType())
                //Thay doi tu getEXemPaperCreatedDate sang getCreatedDate thi chay dc
            .examDate(LocalDateTime.ofEpochSecond(assignment.getExamPaper().getCreatedDate() / 1000, 0, ZoneOffset.UTC))
            .currentScore(assignment.getScore())
            .newScore(feedback.getNewScore())
            .examType("Thi cuối kỳ") // Default, can be made dynamic
            .feedbackType(feedback.getFeedbackType().name())
            .feedbackTypeDisplay(feedback.getFeedbackType().getDisplayName())
            .reason(feedback.getReason())
            .specificQuestions(feedback.getSpecificQuestions())
            .attachmentUrl(feedback.getAttachmentUrl())
            .status(feedback.getFeedbackStatus().name())
            .statusDisplay(feedback.getFeedbackStatus().name())
            .staffResponse(feedback.getStaffResponse())
            .submittedAt(feedback.getSubmittedAt())
            .processedAt(feedback.getProcessedAt())
            .studentId(feedback.getStudent().getId())
            .assignmentId(feedback.getAssignment().getId())
                .staffId(feedback.getStaff().getId())

            .build();
    }
}
