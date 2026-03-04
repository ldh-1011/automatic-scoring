package udpm.hn.server.core.manage.test.service;

import udpm.hn.server.core.common.base.PageableRequest;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.manage.test.model.request.TestClassSubjectRequest;
import udpm.hn.server.core.manage.test.model.request.TestExamPaperRequest;

import java.util.List;

public interface TestService {
    ResponseObject<?> getAllClassSubjectAndStaff(String staffId,  TestClassSubjectRequest request);

    ResponseObject<?> findByExamAnswerAndExamPaperId(String examPaperId, PageableRequest pageableRequest);

    ResponseObject<?> changeClassSubjectStatus(String classSubjectID);

    ResponseObject<?> finAllExamPaper(String staffId, TestExamPaperRequest request);

    ResponseObject<?> createExamPaper(TestExamPaperRequest request);

    ResponseObject<?> updateExamPaper(String examId, TestExamPaperRequest request);

    ResponseObject<?> getExamDetail(String staffId, String classSubjectId, String examId);

    ResponseObject<?> changeExamStatus(String examID);
}
