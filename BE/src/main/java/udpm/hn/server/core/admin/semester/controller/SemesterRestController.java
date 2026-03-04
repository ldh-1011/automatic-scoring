package udpm.hn.server.core.admin.semester.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.semester.model.request.CreateUpdateSemesterRequest;
import udpm.hn.server.core.admin.semester.model.request.SemesterRequest;
import udpm.hn.server.core.admin.semester.service.SemesterService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_SEMESTER)
public class SemesterRestController {

    private final SemesterService semesterService;

    @GetMapping
    public ResponseEntity<?> getAll(SemesterRequest request) {
        return Helper.createResponseEntity(semesterService.getAllSemester(request));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateUpdateSemesterRequest createUpdateSemesterRequest) {
        return Helper.createResponseEntity(semesterService.createSemester(createUpdateSemesterRequest));
    }

    @PutMapping
    public ResponseEntity<?> update(@RequestBody CreateUpdateSemesterRequest createUpdateSemesterRequest) {
        return Helper.createResponseEntity(semesterService.updateSemester(createUpdateSemesterRequest));
    }

    @GetMapping("/{semesterId}")
    public ResponseEntity<?> getSemesterById(@PathVariable String semesterId) {
        return Helper.createResponseEntity(semesterService.getSemesterById(semesterId));
    }

    @PutMapping("/status/{semesterId}")
    public ResponseEntity<?> statusChangeSemester(@PathVariable String semesterId) {
        return Helper.createResponseEntity(semesterService.statusChangeSemester(semesterId));
    }

}
