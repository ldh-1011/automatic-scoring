package udpm.hn.server.core.admin.classSubject.sevrice.Ipml;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.server.core.admin.classSubject.model.request.ClassSubjectDetailRequest;
import udpm.hn.server.core.admin.classSubject.model.request.ClassSubjectRequest;
import udpm.hn.server.core.admin.classSubject.model.request.CreateUpdateClassSubjectRequest;
import udpm.hn.server.core.admin.classSubject.model.request.StudentClassSubjectRequest;
import udpm.hn.server.core.admin.classSubject.model.response.ClassSubjectResponse;
import udpm.hn.server.core.admin.classSubject.repository.*;
import udpm.hn.server.core.admin.classSubject.sevrice.ClassSubjectService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.*;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.study;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.HistoryLogUtils;
import udpm.hn.server.repository.AssignmentRepository;
import udpm.hn.server.core.admin.classSubject.model.response.ClassSubjectDetailViewResponse;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ClassSubjectImpl implements ClassSubjectService {
    private final ClassSubjectExtendRepository classSubjectExtendRepository;

    private final BlockClassSubjectRepository blockClassSubjectRepository;

    private final FacilitySubjectRepository facilitySubjectRepository;

    private final StaffClassSubjectRepository staffClassSubjectRepository;

    private final SubjectClassSubjectRepository subjectClassSubjectRepository;

    private final StudentClassExtenRepository studentClassExtenRepository;

    private final StudentClassSubjectExtenRepository studentClassSubjectExtenRepository;

    private final HistoryLogUtils historyLogUtils;

    private final AssignmentRepository assignmentRepository;

    @Override
    public ResponseObject<?> getAllClassSubject(ClassSubjectRequest request) {
        Pageable pageable = Helper.createPageable(request, "createdDate");
        return new ResponseObject<>(
                PageableObject.of(classSubjectExtendRepository.searchClassSubjects(pageable, request)),
                HttpStatus.OK,
                "Lấy thành công lớp môn");
    }

    @Override
    public ResponseObject<?> createClassSubject(CreateUpdateClassSubjectRequest request) {
        Optional<Block> blockOptional = blockClassSubjectRepository.findById(request.getBlockId());
        if (blockOptional.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy block này");
        }

        Block block = blockOptional.get();
        if (request.getDay() <= block.getStartTime() || request.getDay() >= block.getEndTime()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Ngày phải nằm trong block");
        }

        Optional<Facility> facilityOptional = facilitySubjectRepository.findById(request.getFacility());
        if (facilityOptional.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy cơ sở");
        }

        Optional<Staff> staffOptional = staffClassSubjectRepository.findByCodeAndStatus(request.getStaffCode(),
                EntityStatus.ACTIVE);
        if (staffOptional.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy nhân viên");
        }

        Optional<Subject> subjectOptional = subjectClassSubjectRepository.findBySubjectCode(request.getSubjectCode());
        if (subjectOptional.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy môn học");
        }

        Semester semester = block.getSemester();
        if (semester == null) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy kỳ học");
        }

        Optional<ClassSubject> duplicateShift = classSubjectExtendRepository.findDuplicateShift(
                block, facilityOptional.get(), staffOptional.get(), request.getDay(),
                study.valueOf(request.getStudy()));

        if (duplicateShift.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.CONFLICT, "Ca học này đã tồn tại cho giảng viên trong block");
        }

        Optional<ClassSubject> classSubjectOptional = classSubjectExtendRepository
                .findByClassSubjectCodeAndBlockAndFacilityAndSubject(request.getClassSubjectCode(),
                        block, facilityOptional.get(), subjectOptional.get());
        if (classSubjectOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.CONFLICT, "Mã lớp môn đã tồn tại");
        }

        ClassSubject classSubject = new ClassSubject();
        classSubject.setClassSubjectCode(request.getClassSubjectCode());
        classSubject.setDay(request.getDay());
        classSubject.setStudy(study.valueOf(request.getStudy()));
        classSubject.setBlock(block);
        classSubject.setFacility(facilityOptional.get());
        classSubject.setStaff(staffOptional.get());
        classSubject.setSubject(subjectOptional.get());
        classSubject.setStatus(EntityStatus.ACTIVE);
        classSubjectExtendRepository.save(classSubject);

        List<StudentClassSubjectRequest> addedStudents = new ArrayList<>();
        for (String studentCode : request.getStudentCodes()) {
            Optional<Student> optionalStudent = studentClassExtenRepository.findByCode(studentCode);
            if (optionalStudent.isEmpty()) {
                return new ResponseObject<>(null, HttpStatus.NOT_FOUND,
                        "Không tìm thấy sinh viên có mã: " + studentCode);
            }

            Student student = optionalStudent.get();
            boolean exists = studentClassSubjectExtenRepository.existsStudentInClassSubject(student.getId(),
                    classSubject.getId());
            if (exists) {
                return new ResponseObject<>(null, HttpStatus.CONFLICT,
                        "Sinh viên " + studentCode + " đã có trong lớp môn này");
            }

            boolean duplicate = studentClassSubjectExtenRepository.existsStudentDuplicateShift(
                    student.getId(), block, request.getDay(), study.valueOf(request.getStudy()));
            if (duplicate) {
                return new ResponseObject<>(null, HttpStatus.CONFLICT,
                        "Sinh viên " + student.getCode() + " đã có ca học trùng trong block");
            }

            StudentClassSubject studentClassSubject = new StudentClassSubject();
            studentClassSubject.setStudent(student);
            studentClassSubject.setClassSubject(classSubject);
            studentClassSubject.setStatus(EntityStatus.ACTIVE);
            studentClassSubjectExtenRepository.save(studentClassSubject);

            addedStudents.add(new StudentClassSubjectRequest(
                    student.getCode(), student.getName(), student.getEmail()));
        }
        return new ResponseObject<>(classSubject, HttpStatus.CREATED, "Thêm thành công");
    }

    @Override
    @Transactional
    public ResponseObject<?> updateClassSubject(String classSubjectId, CreateUpdateClassSubjectRequest request) {
        Optional<ClassSubject> classSubjectOptional = classSubjectExtendRepository.findById(classSubjectId);
        if (classSubjectOptional.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy lớp môn");
        }

        Optional<Block> blockOptional = blockClassSubjectRepository.findById(request.getBlockId());
        if (blockOptional.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy block");
        }

        Block block = blockOptional.get();
        if (request.getDay() <= block.getStartTime() || request.getDay() >= block.getEndTime()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Ngày phải nằm trong khoảng thời gian của block");
        }

        Optional<Facility> facilityOptional = facilitySubjectRepository.findById(request.getFacility());
        if (facilityOptional.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy cơ sở");
        }

        Optional<Staff> staffOptional = staffClassSubjectRepository.findByCodeAndStatus(request.getStaffCode(),
                EntityStatus.ACTIVE);
        if (staffOptional.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy nhân viên");
        }

        Optional<Subject> subjectOptional = subjectClassSubjectRepository.findBySubjectCode(request.getSubjectCode());
        if (subjectOptional.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy môn học");
        }

        Semester semester = block.getSemester();
        if (semester == null) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy kỳ học");
        }

        ClassSubject classSubject = classSubjectOptional.get();
        classSubject.setClassSubjectCode(request.getClassSubjectCode());
        classSubject.setDay(request.getDay());
        classSubject.setStudy(study.valueOf(request.getStudy()));
        classSubject.setBlock(block);
        classSubject.setFacility(facilityOptional.get());
        classSubject.setStaff(staffOptional.get());
        classSubject.setSubject(subjectOptional.get());
        classSubject.setStatus(EntityStatus.ACTIVE);
        classSubjectExtendRepository.save(classSubject);

        List<StudentClassSubject> currentStudents = studentClassSubjectExtenRepository
                .findByClassSubject_Id(classSubject.getId());

        Set<String> requestedCodes = new HashSet<>(request.getStudentCodes());

        for (StudentClassSubject scs : currentStudents) {
            if (!requestedCodes.contains(scs.getStudent().getCode())) {
                studentClassSubjectExtenRepository.delete(scs);
            }
        }

        List<StudentClassSubjectRequest> addedStudents = new ArrayList<>();
        for (String studentCode : request.getStudentCodes()) {
            Optional<Student> optionalStudent = studentClassExtenRepository.findByCode(studentCode);
            if (optionalStudent.isEmpty()) {
                return new ResponseObject<>(null, HttpStatus.NOT_FOUND,
                        "Không tìm thấy sinh viên có mã: " + studentCode);
            }

            Student student = optionalStudent.get();
            boolean exists = studentClassSubjectExtenRepository.existsStudentInClassSubject(student.getId(),
                    classSubject.getId());
            if (exists) {
                continue;
            }

            boolean duplicate = studentClassSubjectExtenRepository.existsStudentDuplicateShift(
                    student.getId(), block, request.getDay(), study.valueOf(request.getStudy()));
            if (duplicate) {
                return new ResponseObject<>(null, HttpStatus.CONFLICT,
                        "Sinh viên " + student.getCode() + " đã có ca học trùng trong block");
            }

            StudentClassSubject studentClassSubject = new StudentClassSubject();
            studentClassSubject.setStudent(student);
            studentClassSubject.setClassSubject(classSubject);
            studentClassSubject.setStatus(EntityStatus.ACTIVE);
            studentClassSubjectExtenRepository.save(studentClassSubject);

            addedStudents.add(new StudentClassSubjectRequest(
                    student.getCode(), student.getName(), student.getEmail()));
        }

        return new ResponseObject<>(addedStudents, HttpStatus.OK, "Cập nhật thành công");
    }

    @Override
    public ResponseObject<?> getClassSubjectById(String classSubjectId) {
        Optional<ClassSubjectResponse> classSubjectOpt = classSubjectExtendRepository
                .getDetailClassSubject(classSubjectId);

        if (classSubjectOpt.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Không tìm thấy lớp môn học");
        }

        ClassSubjectResponse classSubject = classSubjectOpt.get();

        // Lấy danh sách sinh viên
        List<StudentClassSubject> studentClassSubjects = studentClassSubjectExtenRepository
                .findAllByClassSubject_Id(classSubjectId);

        List<StudentClassSubjectRequest> students = studentClassSubjects.stream()
                .map(scs -> {
                    Student student = scs.getStudent();
                    return new StudentClassSubjectRequest(
                            student.getCode(),
                            student.getName(),
                            student.getEmail());
                })
                .toList();

        ClassSubjectDetailRequest detailResponse = new ClassSubjectDetailRequest(classSubject, students);
        return new ResponseObject<>(detailResponse, HttpStatus.OK, "Lấy danh sách thành công");
    }

    @Override
    public ResponseObject<?> getLogsImportClassSubject(int page, int size) {
        List<HistoryImport> listLogRaw = historyLogUtils.getHistoryImport();
        listLogRaw.sort(Comparator.comparing(HistoryImport::getCreatedDate).reversed());
        return new ResponseObject<>(listLogRaw, HttpStatus.OK, "Lấy lịch sử thành công");
    }

    @Override
    @Transactional
    public ResponseObject<?> delete(String id) {
        studentClassSubjectExtenRepository.deleteByClassSubjectId(id);
        classSubjectExtendRepository.deleteById(id);

        return new ResponseObject<>(null, HttpStatus.OK, "Xóa thành công lớp môn");
    }

    @Override
    public ResponseObject<?> getDetailWithStudents(String id) {
        ClassSubject classSubject = classSubjectExtendRepository.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Không tìm thấy lớp môn"));

        List<StudentClassSubject> enrolled = studentClassSubjectExtenRepository.findAllByClassSubject_Id(id);

        List<Assignment> assignments = assignmentRepository.findByClassSubject_Id(id);

        Map<String, List<Assignment>> assignmentsByStudent = assignments.stream()
                .collect(java.util.stream.Collectors.groupingBy(a -> a.getStudent().getId()));

        List<ClassSubjectDetailViewResponse.EnrolledStudentDTO> enrolledStudentDTOs = enrolled.stream().map(scs -> {
            Student s = scs.getStudent();
            List<Assignment> studentAssignments = assignmentsByStudent.getOrDefault(s.getId(), new ArrayList<>());
            List<ClassSubjectDetailViewResponse.AssignmentDTO> assignmentDTOs = studentAssignments.stream()
                    .map(a -> ClassSubjectDetailViewResponse.AssignmentDTO.builder()
                            .assignmentId(a.getId())
                            .assignmentName(a.getExamPaper() != null ? a.getExamPaper().getExamPaperType()
                                    : "Bài tập không xác định")
                            .status((a.getSubmittedAt() != null || a.getFileUrl() != null) ? "Đã nộp" : "Chưa nộp")
                            .build())
                    .toList();

            return ClassSubjectDetailViewResponse.EnrolledStudentDTO.builder()
                    .studentId(s.getId())
                    .studentCode(s.getCode())
                    .studentName(s.getName())
                    .assignments(assignmentDTOs)
                    .build();
        }).toList();

        ClassSubjectDetailViewResponse response = ClassSubjectDetailViewResponse.builder()
                .classSubjectCode(classSubject.getClassSubjectCode())
                .subjectName(classSubject.getSubject().getName())
                .shift(classSubject.getStudy().name())
                .facilityName(classSubject.getFacility().getName())
                .blockSemesterName(classSubject.getBlock().getName() + " - "
                        + classSubject.getBlock().getSemester().getSemesterName() + " "
                        + classSubject.getBlock().getSemester().getYear())
                .status(classSubject.getStatus().ordinal())
                .enrolledStudents(enrolledStudentDTOs)
                .nonEnrolledStudents(new ArrayList<>())
                .build();

        return new ResponseObject<>(response, HttpStatus.OK, "Lấy chi tiết thành công");
    }
}