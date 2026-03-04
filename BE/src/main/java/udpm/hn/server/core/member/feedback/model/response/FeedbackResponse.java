package udpm.hn.server.core.member.feedback.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import udpm.hn.server.entity.Feedback;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackResponse {
    private String id;
    private String subjectName;
    private String subjectCode;
    private String className;
    private String examPaperCode;
    private LocalDateTime examDate;
    private Float currentScore;
    private Float newScore;
    private String examType;
    private String feedbackType;
    private String feedbackTypeDisplay;
    private String reason;
    private String specificQuestions;
    private String attachmentUrl;
    private String status;
    private String statusDisplay;
    private String staffResponse;
    private LocalDateTime submittedAt;
    private LocalDateTime processedAt;
    private String studentId;
    private String assignmentId;
    private String staffId; // Ha them staffID

}
