package udpm.hn.server.core.member.feedback.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import udpm.hn.server.entity.Feedback;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateFeedbackRequest {
    @NotNull(message = "Assignment ID is required")
    private String assignmentId;

    @NotNull(message = "Feedback type is required")
    private Feedback.FeedbackType feedbackType;

    @NotBlank(message = "Reason is required")
    private String reason;

    private String specificQuestions; // JSON string for specific question numbers
    private String attachmentUrl;

}
