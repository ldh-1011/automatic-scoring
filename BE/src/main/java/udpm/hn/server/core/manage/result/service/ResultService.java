package udpm.hn.server.core.manage.result.service;

import udpm.hn.server.core.common.base.PageableRequest;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.manage.result.model.request.ResultAssignmentRequest;
import udpm.hn.server.core.manage.result.model.request.ResultClassSubjectRequest;

public interface ResultService {
    ResponseObject<?> getAllClassSubjectAndStaff(String staffId,  ResultClassSubjectRequest request);

    ResponseObject<?> getAllStudent(String staffId, String classSubjectCode, ResultAssignmentRequest request);

    ResponseObject<?> findByAssignmentId(String assignmentId, PageableRequest pageableRequest);

    ResponseObject<?> deleteAssignment(String assignmentId);

}
