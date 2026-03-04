package udpm.hn.server.core.member.feedback.service;

import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.member.feedback.model.request.CreateFeedbackRequest;
import org.springframework.data.domain.Pageable;

public interface FeedbackService {
    ResponseObject<?> getSubmittedAssignments(String studentId);
    ResponseObject<?> getFeedbackHistory(String studentId, Pageable pageable);
    ResponseObject<?> createFeedback(String studentId, CreateFeedbackRequest request);
    ResponseObject<?> getFeedbackDetail(String studentId, String feedbackId);
}
