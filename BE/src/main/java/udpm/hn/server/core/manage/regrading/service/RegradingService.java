package udpm.hn.server.core.manage.regrading.service;

import jakarta.validation.Valid;
import udpm.hn.server.core.common.base.PageableRequest;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.manage.regrading.model.request.RegradingFeedbacktRequest;
import udpm.hn.server.core.manage.regrading.model.request.RegradingStudentRequest;
import udpm.hn.server.core.manage.regrading.model.request.RegradingUpdateRequest;
import udpm.hn.server.core.manage.regrading.repository.RegradingFeedbackRepository;
import udpm.hn.server.core.manage.result.model.request.ResultAssignmentRequest;

public interface RegradingService {
    ResponseObject<?>getAllClassSubjectRegrading(String staffId, RegradingStudentRequest studentRequest);
    ResponseObject<?> getAllStudentRegrading(String staffId, String classSubjectCode, RegradingFeedbacktRequest request);
    ResponseObject<?> findByAssignmentId(String assignmentId, PageableRequest pageableRequest);

    ResponseObject<?> deleteFeedback(String feedbackId);
    ResponseObject<?> updateFeedback(String feedbackId, @Valid RegradingUpdateRequest request);
}
