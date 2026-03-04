package udpm.hn.server.core.manage.test.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.PageableRequest;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.manage.test.model.request.CreateExamPaperResponse;
import udpm.hn.server.core.manage.test.model.request.TestClassSubjectRequest;
import udpm.hn.server.core.manage.test.model.request.TestExamPaperRequest;
import udpm.hn.server.core.manage.test.model.request.TestStudentClassSubjectRequest;
import udpm.hn.server.core.manage.test.model.response.ExamPaperDetailResponse;
import udpm.hn.server.core.manage.test.repository.*;
import udpm.hn.server.core.manage.test.service.TestService;
import udpm.hn.server.entity.*;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.repository.ExamClassSubjectRepository;
import udpm.hn.server.repository.StaffRepository;
import udpm.hn.server.repository.StudentClassSubjectRepository;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.SecurityUtils;

import java.util.*;

@Service
@RequiredArgsConstructor
public class TestServiceImpl implements TestService {

        private final TestClassSubjectRepository testClassSubjectRepository;

        private final TestExamPaPerRepository testExamPaPerRepository;

        private final ExamClassSubjectRepository examClassSubjectRepository;

        private final TestAssignmentRepository testAssignmentRepository;

        private final TestStudentRepository studentRepository;

        private final StaffRepository staffRepository;

        private final TestExamAnswersRepository testExamAnswersRepository;

        private final StudentClassSubjectRepository studentClassSubjectRepository;

        @Override
        public ResponseObject<?> getAllClassSubjectAndStaff(String staffId, TestClassSubjectRequest request) {
                Pageable pageable = Helper.createPageable(request, "created_date");
                return new ResponseObject<>(
                                PageableObject.of(
                                                testClassSubjectRepository.findByStaffIdAndFilters(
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
        public ResponseObject<?> findByExamAnswerAndExamPaperId(String examPaperId, PageableRequest pageableRequest) {
                Pageable pageable = Helper.createPageable(pageableRequest, "created_date");
                return new ResponseObject<>(
                                PageableObject.of(
                                                testExamAnswersRepository.findByExamAnswerAndExamPaperId(examPaperId,
                                                                pageable)),
                                HttpStatus.OK,
                                "Lấy thành công đáp án");
        }

        @Override
        public ResponseObject<?> changeClassSubjectStatus(String classSubjectID) {
                ClassSubject classSubject = testClassSubjectRepository.findByClassSubjectCode(classSubjectID)
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Không tìm thấy ClassSubject với id = " + classSubjectID));

                classSubject.setStatus(
                                classSubject.getStatus() != EntityStatus.ACTIVE
                                                ? EntityStatus.ACTIVE
                                                : EntityStatus.INACTIVE);
                testClassSubjectRepository.save(classSubject);

                return new ResponseObject<>(null, HttpStatus.CREATED, "Cập nhật thành công trạng thái");
        }

        @Override
        public ResponseObject<?> finAllExamPaper(String staffId, TestExamPaperRequest request) {
                Pageable pageable = Helper.createPageable(request, "created_date");
                return new ResponseObject<>(
                                PageableObject.of(
                                                testExamPaPerRepository.findByExamPaperStaffIdAndClassSubject(
                                                                staffId,
                                                                request.getClassSubjectId(),
                                                                request.getExamPaperCode(),
                                                                pageable)),
                                HttpStatus.OK,
                                "Lấy thành công danh sách bài thi");
        }

        @Override
        public ResponseObject<?> createExamPaper(TestExamPaperRequest request) {
                Optional<ExamPaper> examPaperOpt = testExamPaPerRepository
                                .findByExamPaperType(request.getExamPaperCode());
                if (examPaperOpt.isPresent()) {
                        return new ResponseObject<>(null, HttpStatus.CONFLICT, "Mã đề thi đã tồn tại");
                }

                String staffId = SecurityUtils.getCurrentUserId();
                Staff staff = staffRepository.findById(staffId)
                                .orElseThrow(() -> new RuntimeException("Staff không tồn tại"));

                ExamPaper examPaper = new ExamPaper();
                examPaper.setExamPaperType(request.getExamPaperCode());
                examPaper.setPath(request.getPath());
                examPaper.setStatus(request.getStatus());
                examPaper.setCreatedDate(System.currentTimeMillis());
                examPaper.setLastModifiedDate(System.currentTimeMillis());
                examPaper.setStaff(staff);

                ExamPaper savedExamPaper = testExamPaPerRepository.save(examPaper);

                ClassSubject classSubject = testClassSubjectRepository
                                .findById(request.getClassSubjectId())
                                .orElseThrow(() -> new RuntimeException("ClassSubject không tồn tại"));

                ExamClassSubject examClassSubject = new ExamClassSubject();
                examClassSubject.setExamPaper(savedExamPaper);
                examClassSubject.setClassSubject(classSubject);

                ExamClassSubject savedExamClassSubject = examClassSubjectRepository.save(examClassSubject);

                List<TestStudentClassSubjectRequest> addedStudents = new ArrayList<>();
                if (request.getStudentCodes() != null) {
                        // Check trùng student trong request
                        Set<String> uniqueCodes = new HashSet<>();
                        for (String studentCode : request.getStudentCodes()) {
                                if (!uniqueCodes.add(studentCode)) {
                                        return new ResponseObject<>(null, HttpStatus.CONFLICT,
                                                        "Sinh viên " + studentCode
                                                                        + " bị trùng trong danh sách request");
                                }
                        }

                        for (String studentCode : request.getStudentCodes()) {
                                Optional<Student> optionalStudent = studentRepository.findByCode(studentCode);
                                if (optionalStudent.isEmpty()) {
                                        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST,
                                                        "Mã sinh viên '" + studentCode
                                                                        + "' không tồn tại trong hệ thống");
                                }

                                Student student = optionalStudent.get();

                                boolean isInClass = studentClassSubjectRepository
                                                .existsByStudentAndClassSubject(student, classSubject);
                                if (!isInClass) {
                                        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST,
                                                        "Sinh viên " + studentCode
                                                                        + " không tồn tại trong lớp môn này");
                                }

                                boolean check = studentClassSubjectRepository
                                                .existsByStudentIdAndClassSubjectId(student.getId(),
                                                                classSubject.getId());
                                if (!check) {
                                        return new ResponseObject<>(null, HttpStatus.BAD_REQUEST,
                                                        "Sinh viên " + studentCode
                                                                        + " không tồn tại trong lớp môn này");
                                }

                                boolean exists = testAssignmentRepository.existsByExamPaperAndClassSubjectAndStudent(
                                                savedExamPaper, classSubject, student);
                                if (exists)
                                        continue;

                                Assignment assignment = new Assignment();
                                assignment.setExamPaper(savedExamPaper);
                                assignment.setClassSubject(classSubject);
                                assignment.setStudent(student);
                                assignment.setStatus(EntityStatus.INACTIVE);
                                assignment.setCreatedDate(System.currentTimeMillis());

                                testAssignmentRepository.save(assignment);

                                addedStudents.add(new TestStudentClassSubjectRequest(
                                                student.getCode(), student.getName(), student.getEmail()));
                        }
                }

                // ===== 6. Response =====
                CreateExamPaperResponse response = new CreateExamPaperResponse(
                                savedExamPaper.getId(),
                                savedExamClassSubject.getId(),
                                classSubject.getId(),
                                addedStudents);

                return new ResponseObject<>(response, HttpStatus.CREATED, "Tạo đề thi thành công");
        }

        @Override
        public ResponseObject<?> updateExamPaper(String examId, TestExamPaperRequest request) {
                Optional<ExamPaper> optionalExamPaper = testExamPaPerRepository.findById(examId);
                if (optionalExamPaper.isEmpty()) {
                        return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy bài thi này");
                }
                ExamPaper examPaper = optionalExamPaper.get();

                Optional<ExamPaper> examPaperOpt = testExamPaPerRepository
                                .findByExamPaperType(request.getExamPaperCode());
                if (examPaperOpt.isPresent() && !examPaperOpt.get().getId().equals(examId)) {
                        return new ResponseObject<>(null, HttpStatus.CONFLICT, "Mã đề thi đã tồn tại");
                }

                examPaper.setExamPaperType(request.getExamPaperCode());
                examPaper.setPath(request.getPath());
                examPaper.setStatus(EntityStatus.ACTIVE);
                examPaper.setLastModifiedDate(System.currentTimeMillis());

                ExamPaper savedExamPaper = testExamPaPerRepository.save(examPaper);

                ClassSubject classSubject = testClassSubjectRepository
                                .findById(request.getClassSubjectId())
                                .orElseThrow(() -> new RuntimeException("ClassSubject không tồn tại"));

                ExamClassSubject examClassSubject = examClassSubjectRepository
                                .findByExamPaperId(savedExamPaper.getId())
                                .orElse(new ExamClassSubject());

                examClassSubject.setExamPaper(savedExamPaper);
                examClassSubject.setClassSubject(classSubject);
                ExamClassSubject savedExamClassSubject = examClassSubjectRepository.save(examClassSubject);

                Set<String> newStudentCodes = request.getStudentCodes() != null
                                ? new HashSet<>(request.getStudentCodes())
                                : new HashSet<>();

                List<Assignment> currentAssignments = testAssignmentRepository
                                .findByExamPaperAndClassSubject(savedExamPaper, classSubject);

                for (Assignment assignment : currentAssignments) {
                        if (!newStudentCodes.contains(assignment.getStudent().getCode())) {
                                testAssignmentRepository.delete(assignment);
                        }
                }

                Set<String> uniqueCodes = new HashSet<>();
                for (String studentCode : newStudentCodes) {
                        if (!uniqueCodes.add(studentCode)) {
                                return new ResponseObject<>(null, HttpStatus.CONFLICT,
                                                "Sinh viên " + studentCode + " bị trùng trong danh sách request");
                        }
                }

                List<TestStudentClassSubjectRequest> addedStudents = new ArrayList<>();

                for (String studentCode : newStudentCodes) {
                        Optional<Student> optionalStudent = studentRepository.findByCode(studentCode);
                        if (optionalStudent.isEmpty()) {
                                return new ResponseObject<>(null, HttpStatus.BAD_REQUEST,
                                                "Mã sinh viên '" + studentCode + "' không tồn tại trong hệ thống");
                        }

                        Student student = optionalStudent.get();

                        boolean check = studentClassSubjectRepository
                                        .existsByStudentIdAndClassSubjectId(student.getId(), classSubject.getId());
                        if (!check) {
                                return new ResponseObject<>(null, HttpStatus.BAD_REQUEST,
                                                "Sinh viên " + studentCode + " không tồn tại trong lớp môn này");
                        }

                        boolean assignedToOther = testAssignmentRepository
                                        .existsByClassSubjectAndStudentAndExamPaperNot(classSubject, student,
                                                        savedExamPaper);
                        if (assignedToOther) {
                                return new ResponseObject<>(null, HttpStatus.CONFLICT,
                                                "Sinh viên " + studentCode
                                                                + " đã được gán vào một mã đề khác trong lớp học phần này");
                        }

                        boolean exists = testAssignmentRepository.existsByExamPaperAndClassSubjectAndStudent(
                                        savedExamPaper, classSubject, student);
                        if (exists)
                                continue;

                        Assignment assignment = new Assignment();
                        assignment.setExamPaper(savedExamPaper);
                        assignment.setClassSubject(classSubject);
                        assignment.setStudent(student);
                        assignment.setStatus(EntityStatus.ACTIVE);
                        assignment.setCreatedDate(System.currentTimeMillis());

                        testAssignmentRepository.save(assignment);

                        addedStudents.add(new TestStudentClassSubjectRequest(
                                        student.getCode(), student.getName(), student.getEmail()));
                }

                CreateExamPaperResponse response = new CreateExamPaperResponse(
                                savedExamPaper.getId(),
                                savedExamClassSubject.getId(),
                                classSubject.getId(),
                                addedStudents);

                return new ResponseObject<>(response, HttpStatus.OK, "Cập nhật đề thi thành công");
        }

        @Override
        public ResponseObject<?> getExamDetail(String examId, String staffId, String classSubjectId) {
                staffId = SecurityUtils.getCurrentUserId();
                List<ExamPaperDetailResponse> rows = testExamPaPerRepository.findExamDetail(staffId, classSubjectId,
                                examId);

                if (rows.isEmpty()) {
                        throw new EntityNotFoundException("Không tìm thấy bài thi với id: " + examId);
                }

                ExamPaperDetailResponse first = rows.get(0);

                List<String> students = rows.stream()
                                .map(ExamPaperDetailResponse::getStudentInfo)
                                .filter(Objects::nonNull)
                                .toList();

                Map<String, Object> result = new HashMap<>();
                result.put("id", first.getId());
                result.put("examPaperCode", first.getExamPaperCode());
                result.put("path", first.getPath());
                result.put("status", first.getStatus());
                result.put("classSubjectCode", first.getClassSubjectCode());
                result.put("students", students);

                return new ResponseObject<>(result, HttpStatus.OK, "Lấy chi tiết thành công");
        }

        @Override
        public ResponseObject<?> changeExamStatus(String examID) {
                ExamPaper examPaper = testExamPaPerRepository.findById(examID)
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Không tìm thấy ClassSubject với id = " + examID));

                examPaper.setStatus(
                                examPaper.getStatus() != EntityStatus.ACTIVE
                                                ? EntityStatus.ACTIVE
                                                : EntityStatus.INACTIVE);
                testExamPaPerRepository.save(examPaper);

                return new ResponseObject<>(null, HttpStatus.CREATED, "Cập nhật thành công trạng thái");
        }
}
