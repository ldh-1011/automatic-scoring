package udpm.hn.server.core.admin.classSubject.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.classSubject.model.request.BlockRequest;
import udpm.hn.server.core.admin.classSubject.model.request.ClassSubjectRequest;
import udpm.hn.server.core.admin.classSubject.model.request.CreateUpdateClassSubjectRequest;
import udpm.hn.server.core.admin.classSubject.model.request.SemesterRequest;
import udpm.hn.server.core.admin.classSubject.sevrice.ClassSubjectService;
import udpm.hn.server.core.admin.classSubject.sevrice.Ipml.ClassSubjectCommonService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequestMapping(MappingConstants.API_ADMIN_CLASS_SUBJECT)
@RequiredArgsConstructor
public class ClassSubjectController {
    private final ClassSubjectService classSubjectService;

    private final ClassSubjectCommonService commonService;

    @GetMapping
    public ResponseEntity<?> findAll(ClassSubjectRequest request) {
        return Helper.createResponseEntity(classSubjectService.getAllClassSubject(request));
    }

    @PostMapping("/add")
    public ResponseEntity<?> create(@RequestBody CreateUpdateClassSubjectRequest request) {
        return Helper.createResponseEntity(classSubjectService.createClassSubject(request));
    }

    @PutMapping("/update/{classSubjectId}")
    public ResponseEntity<?> update(@PathVariable String classSubjectId,
            @RequestBody CreateUpdateClassSubjectRequest request) {
        return Helper.createResponseEntity(classSubjectService.updateClassSubject(classSubjectId, request));
    }

    @GetMapping("/detail/{classSubjectId}")
    public ResponseEntity<?> getById(@PathVariable String classSubjectId) {
        return Helper.createResponseEntity(classSubjectService.getClassSubjectById(classSubjectId));
    }

    @GetMapping("/detail-with-students/{classSubjectId}")
    public ResponseEntity<?> getDetailWithStudents(@PathVariable String classSubjectId) {
        return Helper.createResponseEntity(classSubjectService.getDetailWithStudents(classSubjectId));
    }

    @GetMapping("/block-by-year")
    public ResponseEntity<?> getAllBlockByYear(BlockRequest request) {
        return Helper.createResponseEntity(commonService.getAllBlockByYear(request));
    }

    @GetMapping("/block")
    public ResponseEntity<?> getAllBlock(BlockRequest request) {
        return Helper.createResponseEntity(commonService.getAllBlock(request));
    }

    @GetMapping("/semester-by-name-year")
    public ResponseEntity<?> findByNameAndYear(SemesterRequest request) {
        return Helper.createResponseEntity(commonService.findBySemesterByNameAndYear(request));
    }

    @GetMapping("/facility")
    public ResponseEntity<?> getAllFacility() {
        return Helper.createResponseEntity(commonService.getAllFacility());
    }

    @GetMapping("/department")
    public ResponseEntity<?> getAllDepartment() {
        return Helper.createResponseEntity(commonService.getAllDepartment());
    }

    @GetMapping("/subject")
    public ResponseEntity<?> getAllSubject() {
        return Helper.createResponseEntity(commonService.getAllSubject());
    }

    @GetMapping("/history")
    public ResponseEntity<?> getLogsImportClassSubject(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "50") int size) {
        return Helper.createResponseEntity(classSubjectService.getLogsImportClassSubject(page, size));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable("id") String id) {
        return Helper.createResponseEntity(classSubjectService.delete(id));
    }
}
