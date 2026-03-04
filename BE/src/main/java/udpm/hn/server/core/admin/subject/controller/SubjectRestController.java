package udpm.hn.server.core.admin.subject.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.admin.subject.model.request.CreateUpdateSubjectRequest;
import udpm.hn.server.core.admin.subject.model.request.SubjectRequest;
import udpm.hn.server.core.admin.subject.service.SubjectService;
import udpm.hn.server.core.admin.subject.service.impl.CommonService;
import udpm.hn.server.utils.Helper;

@RestController
@RequestMapping(udpm.hn.server.infrastructure.constant.MappingConstants.API_ADMIN_SUBJECT)
@RequiredArgsConstructor
public class SubjectRestController {

    private final SubjectService subjectService;

    private final CommonService commonService;

    @GetMapping
    public ResponseEntity<?> getAll(SubjectRequest request) {

        System.out.println("Ngày bắt đầu: " + request.getStartDate());
        return Helper.createResponseEntity(subjectService.getAllSubject(request));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateUpdateSubjectRequest request) {
        return Helper.createResponseEntity(subjectService.createSubject(request));
    }

    @PutMapping("/{subjectId}")
    public ResponseEntity<?> update(@PathVariable String subjectId, @RequestBody CreateUpdateSubjectRequest request) {
        return Helper.createResponseEntity(subjectService.updateSubject(subjectId, request));
    }


    @GetMapping("/{subjectId}")
    public ResponseEntity<?> getById(@PathVariable String subjectId) {
        return Helper.createResponseEntity(subjectService.getSubjectById(subjectId));
    }

    @GetMapping("/department")
    public ResponseEntity<?> getAllDepartment() {
        return Helper.createResponseEntity(commonService.getAllDepartmentSubject());
    }

}
