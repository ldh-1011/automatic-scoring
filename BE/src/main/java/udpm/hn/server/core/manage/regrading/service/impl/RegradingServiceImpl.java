package udpm.hn.server.core.manage.regrading.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.PageableRequest;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.manage.regrading.model.request.RegradingFeedbacktRequest;
import udpm.hn.server.core.manage.regrading.model.request.RegradingStudentRequest;
import udpm.hn.server.core.manage.regrading.model.request.RegradingUpdateRequest;
import udpm.hn.server.core.manage.regrading.repository.RegradingAssignmentDetailRepository;
import udpm.hn.server.core.manage.regrading.repository.RegradingFeedbackRepository;
import udpm.hn.server.core.manage.regrading.repository.RegradingStudentRepository;
import udpm.hn.server.core.manage.regrading.service.RegradingService;

import udpm.hn.server.entity.Assignment;
import udpm.hn.server.entity.Feedback;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RegradingServiceImpl implements RegradingService {
    private final RegradingStudentRepository regradingStudentReponsitory;
    private final RegradingFeedbackRepository regradingFeedbackReponsitory;
    private final RegradingAssignmentDetailRepository regradingAssignmentDetailRepository;

    @Override
    public ResponseObject<?> getAllClassSubjectRegrading(String staffId, RegradingStudentRequest request) {
        Pageable pageable = Helper.createPageable(request, "created_date");
        return new ResponseObject<>(
                PageableObject.of(
                        regradingStudentReponsitory.findByStaffIdAndFilters(
                                staffId,
                                request.getClassSubjectCode(),
                                request.getStatus(),
                                request.getStudy(),
                                request.getBlockName(),
                                pageable)),
                HttpStatus.OK,
                "Lấy thành công lớp môn");
    }

    @Override
    public ResponseObject<?> getAllStudentRegrading(String staffId, String classSubjectCode,
            RegradingFeedbacktRequest request) {
        Pageable pageable = Helper.createPageable(request, "created_date");
        return new ResponseObject<>(
                PageableObject.of(
                        regradingFeedbackReponsitory.findRegradingsByStaffAndClassSubject(
                                staffId,
                                classSubjectCode,
                                request.getStudentCode(),
                                request.getStudentName(),
                                request.getStatus(),
                                pageable)),
                HttpStatus.OK,
                "Lấy đanh sách bài kiểm tra thành công");
    }

    @Override
    public ResponseObject<?> findByAssignmentId(String assignmentId, PageableRequest pageableRequest) {
        Pageable pageable = Helper.createPageable(pageableRequest, "created_date");
        return new ResponseObject<>(
                PageableObject.of(
                        regradingAssignmentDetailRepository.findByAssignmentId(assignmentId, pageable)),
                HttpStatus.OK,
                "Lấy thành công bài làm của sinh viên");
    }

    @Override
    public ResponseObject<?> deleteFeedback(String feedbackId) {
        Optional<Feedback> optionalFeedback = regradingFeedbackReponsitory.findById(feedbackId);

        if (optionalFeedback.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy feedback này");
        }
        Feedback feedback = optionalFeedback.get();
        feedback.setFeedbackStatus(Feedback.FeedbackStatus.REJECTED);

        regradingFeedbackReponsitory.save(feedback);

        return new ResponseObject<>(null, HttpStatus.OK, "Xóa phản hồi thành công");
    }

    @Override
    public ResponseObject<?> updateFeedback(String feedbackId, RegradingUpdateRequest request) {
        Optional<Feedback> optionalFeedback = regradingFeedbackReponsitory.findById(feedbackId);

        if (optionalFeedback.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy feedback này");
        }
        Feedback feedback = optionalFeedback.get();
        feedback.setNewScore(request.getNewScore());
        feedback.setSpecificQuestions(request.getSpecificQuestions());
        feedback.setStaffResponse(request.getStaffResponse());
        feedback.setProcessedAt(LocalDateTime.now());
        feedback.setFeedbackStatus(Feedback.FeedbackStatus.APPROVED);
        regradingFeedbackReponsitory.save(feedback);
        return new ResponseObject<>(null, HttpStatus.OK, "Sửa feed back thành công");
    }
}
