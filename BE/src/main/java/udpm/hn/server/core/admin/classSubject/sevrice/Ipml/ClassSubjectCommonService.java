package udpm.hn.server.core.admin.classSubject.sevrice.Ipml;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import udpm.hn.server.core.admin.classSubject.model.request.BlockRequest;
import udpm.hn.server.core.admin.classSubject.model.request.SemesterRequest;
import udpm.hn.server.core.admin.classSubject.repository.*;
import udpm.hn.server.core.common.base.ResponseObject;

@Component
@RequiredArgsConstructor
public class ClassSubjectCommonService {

    private final BlockClassSubjectRepository blockClassSubjectRepository;

    private final FacilitySubjectRepository facilitySubjectRepository;

    private final SubjectClassSubjectRepository subjectClassSubjectRepository;

    private final SemesterClassSubjectRepository semesterClassSubjectRepository;

    private final DepartmentClassSubjectRepository departmentClassSubjectRepository;

    public ResponseObject<?> findBySemesterByNameAndYear(SemesterRequest request) {
        return new ResponseObject<>(
                semesterClassSubjectRepository.findByNameAndYear(request),
                HttpStatus.OK,
                "Find successfully");
    }

    public ResponseObject<?> getAllBlockByYear(BlockRequest request) {
        return new ResponseObject<>(
                blockClassSubjectRepository.getAllBlockByYear(request),
                HttpStatus.OK,
                "Get all block by year successfully");
    }

    public ResponseObject<?> getAllBlock(BlockRequest request) {
        return new ResponseObject<>(
                blockClassSubjectRepository.getAllBlock(request),
                HttpStatus.OK,
                "Get all block successfully");
    }

    public ResponseObject<?> getAllFacility() {
        return new ResponseObject<>(
                facilitySubjectRepository.findAll(),
                HttpStatus.OK,
                "Get all facility successfully");
    }

    public ResponseObject<?> getAllDepartment() {
        return new ResponseObject<>(
                departmentClassSubjectRepository.getAllDepartment(),
                HttpStatus.OK,
                "Get all Department code successfully");
    }

    public ResponseObject<?> getAllSubject() {
        return new ResponseObject<>(
                subjectClassSubjectRepository.getAllSubject(),
                HttpStatus.OK,
                "Get all subject successfully");
    }
}
