package udpm.hn.server.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.EntityStatus;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@DynamicUpdate
@Builder
@Table(name = "feedback")
public class Feedback extends PrimaryEntity implements Serializable {

    @Column(name = "feedback_type")
    @Enumerated(EnumType.STRING)
    private FeedbackType feedbackType;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "specific_questions", columnDefinition = "TEXT")
    private String specificQuestions; // JSON string for specific question numbers

    @Column(name = "attachment_url")
    private String attachmentUrl;

    @Column(name = "feedback_status")
    @Enumerated(EnumType.STRING)
    private FeedbackStatus feedbackStatus;
    
    @Override
    public EntityStatus getStatus() {
        return EntityStatus.ACTIVE; // Or map from feedbackStatus if needed
    }

    @Column(name = "staff_response", columnDefinition = "TEXT")
    private String staffResponse;

    @Column(name = "new_score")
    private Float newScore;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @ManyToOne
    @JoinColumn(name = "id_student")
    private Student student;

    @ManyToOne
    @JoinColumn(name = "id_assignment")
    private Assignment assignment;

    @ManyToOne
    @JoinColumn(name = "id_staff")
    private Staff staff;

    public enum FeedbackType {
        RECHECK_ALL("Phúc khảo toàn bộ bài thi"),
        SPECIFIC_QUESTIONS("Phúc khảo câu hỏi cụ thể"),
        CALCULATION_CHECK("Kiểm tra lại phép tính điểm");

        private final String displayName;

        FeedbackType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum FeedbackStatus {
        PENDING("Đang xử lý"),
        APPROVED("Đã duyệt"),
        REJECTED("Đã từ chối");

        private final String displayName;

        FeedbackStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}
