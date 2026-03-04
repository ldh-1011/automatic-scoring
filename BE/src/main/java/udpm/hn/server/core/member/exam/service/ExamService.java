package udpm.hn.server.core.member.exam.service;

import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.member.exam.model.request.StudentClassSubjectRequest;

public interface ExamService {

    ResponseObject<?> getAllStudentClassSubjects(StudentClassSubjectRequest request, String studentID);

    ResponseObject<?> getAllAssignmentDetail(String examId);
}
