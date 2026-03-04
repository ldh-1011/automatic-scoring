package udpm.hn.server.core.manage.result.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.PageableRequest;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.manage.result.model.request.ResultAssignmentRequest;
import udpm.hn.server.core.manage.result.model.request.ResultClassSubjectRequest;
import udpm.hn.server.core.manage.result.repository.ResultAssignmentDetailRepository;
import udpm.hn.server.core.manage.result.repository.ResultAssignmentRepository;
import udpm.hn.server.core.manage.result.repository.ResultClassSubjectRepository;
import udpm.hn.server.core.manage.result.service.ResultService;
import udpm.hn.server.core.manage.test.model.request.TestClassSubjectRequest;
import udpm.hn.server.entity.Assignment;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ResultServiceImpl implements ResultService {

    private final ResultClassSubjectRepository resultClassSubjectRepository;

    private final ResultAssignmentRepository resultAssignmentRepository;

    private final ResultAssignmentDetailRepository resultAssignmentDetailRepository;

    @Override
    public ResponseObject<?> getAllClassSubjectAndStaff(String staffId,  ResultClassSubjectRequest request) {
        Pageable pageable = Helper.createPageable(request, "created_date");
        return new ResponseObject<>(
                PageableObject.of(
                        resultClassSubjectRepository.findByStaffIdAndFilters(
                                staffId,
                                request.getClassSubjectCode(),
                                request.getStatus(),
                                request.getStudy(),
                                request.getBlockName(),
                                pageable
                        )
                ),
                HttpStatus.OK,
                "Lấy thành công lớp môn"
        );
    }

    @Override
    public ResponseObject<?> getAllStudent(String staffId, String classSubjectCode, ResultAssignmentRequest request) {
        Pageable pageable = Helper.createPageable(request, "created_date");
        return new ResponseObject<>(
                PageableObject.of(
                        resultAssignmentRepository.findResultsByStaffAndClassSubject(
                                staffId,
                                classSubjectCode,
                                request.getStudentCode(),
                                request.getStudentName(),
                                request.getStatus(),
                                pageable
                        )
                ),
                HttpStatus.OK,
                "Lấy đanh sách bài kiểm tra thành công"
        );
    }

    @Override
    public ResponseObject<?> findByAssignmentId(String assignmentId, PageableRequest pageableRequest){
        Pageable pageable = Helper.createPageable(pageableRequest, "created_date");
        return new ResponseObject<>(
                PageableObject.of(
                        resultAssignmentDetailRepository.findByAssignmentId(assignmentId , pageable)
                ),
                HttpStatus.OK,
                "Lấy thành công bài làm của sinh viên"
        );
    }

    @Override
    public ResponseObject<?> deleteAssignment(String assignmentId) {
        Optional<Assignment> optionalAssignment = resultAssignmentRepository.findById(assignmentId);

        if (optionalAssignment.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy bài thi này");
        }

        Assignment assignment = optionalAssignment.get();

        assignment.setStatus(EntityStatus.INACTIVE);

        assignment.setFileUrl(null);
        assignment.setScore(null);
        assignment.setSubmittedAt(null);

        resultAssignmentRepository.save(assignment);

        resultAssignmentDetailRepository.deleteAllByAssignment_Id(assignmentId);

        return new ResponseObject<>(null, HttpStatus.OK, "Xóa kết quả thành công");
    }
}
