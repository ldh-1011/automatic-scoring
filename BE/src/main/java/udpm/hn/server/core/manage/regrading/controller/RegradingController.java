package udpm.hn.server.core.manage.regrading.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.manage.regrading.model.request.RegradingAssignmentDetailRequest;
import udpm.hn.server.core.manage.regrading.model.request.RegradingFeedbacktRequest;
import udpm.hn.server.core.manage.regrading.model.request.RegradingStudentRequest;
import udpm.hn.server.core.manage.regrading.model.request.RegradingUpdateRequest;
import udpm.hn.server.core.manage.regrading.service.RegradingService;
import udpm.hn.server.core.manage.result.model.request.ResultAssignmentDetailRequest;
import udpm.hn.server.core.manage.result.model.request.ResultAssignmentRequest;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.SecurityUtils;

@RestController()
@RequestMapping(MappingConstants.API_MANAGE_REGRADING)
@RequiredArgsConstructor
public class RegradingController {
    private final RegradingService regradingService;
    @GetMapping("/class-subject-grading")
    public ResponseEntity<?>findall(@ModelAttribute RegradingStudentRequest request) {
        String staffId = SecurityUtils.getCurrentUserId();
        return Helper.createResponseEntity(
                regradingService.getAllClassSubjectRegrading(staffId, request)
        );
    }
    @GetMapping("/student")
    public ResponseEntity<?> getAllStudentRegrading(
            @RequestParam("classSubjectCode") String classSubjectCode,
            @ModelAttribute RegradingFeedbacktRequest request) {

        String staffId = SecurityUtils.getCurrentUserId();
        return Helper.createResponseEntity(
                regradingService.getAllStudentRegrading(staffId, classSubjectCode, request)
        );
    }
    @GetMapping("/assignment/{assignmentId}/details")
    public ResponseEntity<?> getAssignmentDetails(
            @PathVariable("assignmentId") String assignmentId, @ModelAttribute RegradingAssignmentDetailRequest request
    ){
        return Helper.createResponseEntity(
                regradingService.findByAssignmentId(assignmentId , request)
        );
    }
    @PutMapping("/delete/{feedbackId}")
    public ResponseEntity<?> delete(@PathVariable("feedbackId") String feedbackId) {
        return Helper.createResponseEntity(regradingService.deleteFeedback(feedbackId));
    }
    @PutMapping("/update-regrading/{feedbackId}")
    public ResponseEntity<?> update(@PathVariable("feedbackId") String feedbackId, @RequestBody RegradingUpdateRequest request) {
        return Helper.createResponseEntity(regradingService.updateFeedback(feedbackId,request));
    }
}
