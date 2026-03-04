package udpm.hn.server.core.admin.subject.service.impl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import udpm.hn.server.core.admin.subject.model.request.CreateUpdateSubjectRequest;
import udpm.hn.server.core.admin.subject.model.request.SubjectRequest;
import udpm.hn.server.core.admin.subject.repository.DepartmentSubjectRepository;
import udpm.hn.server.core.admin.subject.repository.SFacilityExtendRepository;
import udpm.hn.server.core.admin.subject.repository.SubjectExtendRepository;
import udpm.hn.server.core.admin.subject.service.SubjectService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.Department;
import udpm.hn.server.entity.Facility;
import udpm.hn.server.entity.Subject;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Validated
public class SubjectServiceImpl implements SubjectService {

    private final SubjectExtendRepository SubjectExtendRepository;

    private final DepartmentSubjectRepository DepartmentSubjectRepository;

    private final SFacilityExtendRepository facilityRepository;

    @Override
    public ResponseObject<?> getAllSubject(SubjectRequest request) {
        Pageable pageable = Helper.createPageable(request, "id");
        return new ResponseObject<>(
                PageableObject.of(SubjectExtendRepository.getAllSubject(pageable, request)),
                HttpStatus.OK,
                "Lấy danh sách môn học thành công"
        );
    }

    @Override
    public ResponseObject<?> createSubject(@Valid CreateUpdateSubjectRequest request) {

        Optional<Subject> subjectOptional = SubjectExtendRepository.findBySubjectCode(request.getSubjectCode());
        if (subjectOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Mã môn học đã tồn tại");
        }

        Optional<Department> department = DepartmentSubjectRepository.findById(request.getDepartmentId());
        if (department.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Bộ môn không tồn tại");
        }

        Subject subject = new Subject();
        subject.setName(request.getSubjectName());
        subject.setSubjectCode(request.getSubjectCode());
        subject.setDepartment(department.get());
        subject.setSubjectCode(request.getSubjectCode());
        subject.setCreatedTime(request.getStartDate());
//        subject.setSubjectStatus(SubjectStatus.MO);
        subject.setStatus(EntityStatus.ACTIVE);
        Subject subjectSaved = SubjectExtendRepository.save(subject);


        return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo môn học thành công");
    }

    @Override
    public ResponseObject<?> updateSubject(String subjectId, @Valid CreateUpdateSubjectRequest request) {

        Department department = DepartmentSubjectRepository.findById(request.getDepartmentId()).orElse(null);
        if (department == null) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Bộ môn không tồn tại");
        }


        Optional<Subject> subjectOptional = SubjectExtendRepository.findById(subjectId)
                .map(subject -> {
                    subject.setName(request.getSubjectName());
                    subject.setSubjectCode(request.getSubjectCode());
//                    subject.setSubjectStatus(subject.getSubjectStatus());
                    subject.setCreatedTime(request.getStartDate());
                    subject.setDepartment(department);
                    subject.setStatus(EntityStatus.ACTIVE);
                    return SubjectExtendRepository.save(subject);
                });

        return subjectOptional
                .map(subject -> new ResponseObject<>(null, HttpStatus.OK, "Cập nhật môn học thành công"))
                .orElseGet(() -> new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Môn học không tồn tại"));
    }

    @Override
    public ResponseObject<?> changeSubjectStatus(String subjectId) {
        return null;
    }

    @Override
    public ResponseObject<?> getSubjectById(String subjectId) {
        return SubjectExtendRepository.getDetailSubjectById(subjectId)
                .map(subject -> new ResponseObject<>(subject, HttpStatus.OK, "Lấy thông tin môn học thành công"))
                .orElseGet(() -> new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Môn học không tồn tại"));
    }

}
