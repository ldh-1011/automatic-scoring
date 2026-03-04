package udpm.hn.server.core.member.exam.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.member.exam.model.request.StudentClassSubjectRequest;
import udpm.hn.server.core.member.exam.repository.ClassSubjectStudentRepository;
import udpm.hn.server.core.member.exam.repository.ExamAssignmentDetailRepository;
import udpm.hn.server.core.member.exam.service.ExamService;
import udpm.hn.server.utils.Helper;

@Service
@RequiredArgsConstructor
@Validated
public class ExamServiceImpl implements ExamService {

    private final ClassSubjectStudentRepository classSubjectStudentRepository;

    private final ExamAssignmentDetailRepository examAssignmentDetailRepository;

    private String blankToNull(String str) {
        return (str == null || str.trim().isEmpty()) ? null : str;
    }

    @Override
    public ResponseObject<?> getAllStudentClassSubjects(StudentClassSubjectRequest request, String studentID) {
        try {
            Pageable pageable = Helper.createPageable(request, "id");

            var result = classSubjectStudentRepository.findClassInfoByStudentIdAndExamPaper(
                    studentID,
                    blankToNull(request.getExamPaperCode()),
                    blankToNull(request.getSubjectCode()),
                    blankToNull(request.getClassSubjectCode()),
                    blankToNull(request.getBlockName()),
                    blankToNull(request.getStatus()),
                    pageable
            );


            return new ResponseObject<>(
                    PageableObject.of(result),
                    HttpStatus.OK,
                    "Lấy danh sách môn học thành công"
            );
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public ResponseObject<?> getAllAssignmentDetail(String examId) {
        try {
            var result = examAssignmentDetailRepository.findByExamId(examId);

            return new ResponseObject<>(
                    result,
                    HttpStatus.OK,
                    "Lấy danh sách chi tiết bài thi thành công"
            );
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseObject<>(
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Lỗi khi lấy chi tiết bài thi"
            );
        }
    }

}
