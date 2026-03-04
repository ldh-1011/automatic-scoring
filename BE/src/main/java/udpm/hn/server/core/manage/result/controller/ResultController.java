package udpm.hn.server.core.manage.result.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.common.base.PageableRequest;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.manage.result.model.request.ResultAssignmentDetailRequest;
import udpm.hn.server.core.manage.result.model.request.ResultAssignmentRequest;
import udpm.hn.server.core.manage.result.model.request.ResultClassSubjectRequest;
import udpm.hn.server.core.manage.result.repository.ResultAssignmentRepository;
import udpm.hn.server.core.manage.result.service.ResultService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.SecurityUtils;

@RestController()
@RequestMapping(MappingConstants.API_MANAGE_RESULT)
@RequiredArgsConstructor
public class ResultController {
    private final ResultService resultService;

    @GetMapping("/class-subject")
    public ResponseEntity<?> findAll(@ModelAttribute ResultClassSubjectRequest request) {
        String staffId = SecurityUtils.getCurrentUserId();
        return Helper.createResponseEntity(
                    resultService.getAllClassSubjectAndStaff(staffId, request)
        );
    }

    @GetMapping("/student")
    public ResponseEntity<?> getAllStudent(
            @RequestParam("classSubjectCode") String classSubjectCode,
            @ModelAttribute ResultAssignmentRequest request) {

        String staffId = SecurityUtils.getCurrentUserId();
        return Helper.createResponseEntity(
                resultService.getAllStudent(staffId, classSubjectCode, request)
        );
    }

    @GetMapping("/assignment/{assignmentId}/details")
    public ResponseEntity<?> getAssignmentDetails(
            @PathVariable("assignmentId") String assignmentId, @ModelAttribute ResultAssignmentDetailRequest request
            ){
        return Helper.createResponseEntity(
                resultService.findByAssignmentId(assignmentId , request)
        );
    }

    @DeleteMapping("/delete/{assignmentId}")
    public ResponseEntity<?> delete(@PathVariable("assignmentId") String assignmentId) {
        return Helper.createResponseEntity(resultService .deleteAssignment(assignmentId));
    }
}
