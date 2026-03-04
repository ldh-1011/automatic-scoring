package udpm.hn.server.core.member.feedback.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.member.feedback.model.request.CreateFeedbackRequest;
import udpm.hn.server.core.member.feedback.service.FeedbackService;
import udpm.hn.server.utils.Helper;
import udpm.hn.server.utils.UserContextHelper;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/member/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final UserContextHelper userContextHelper;

    @GetMapping("/assignments")
    public ResponseEntity<?> getSubmittedAssignments() {
        String studentId = userContextHelper.getCurrentUserId();
        return Helper.createResponseEntity(feedbackService.getSubmittedAssignments(studentId));
    }

    @GetMapping("/history")
    public ResponseEntity<?> getFeedbackHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        String studentId = userContextHelper.getCurrentUserId();
        System.out.println("Current studentId = {}"+ studentId);

        return Helper.createResponseEntity(

            feedbackService.getFeedbackHistory(studentId, PageRequest.of(page, size))
        );
    }

    @PostMapping
    public ResponseEntity<?> createFeedback(@Valid @RequestBody CreateFeedbackRequest request) {
        String studentId = userContextHelper.getCurrentUserId();
        return Helper.createResponseEntity(feedbackService.createFeedback(studentId, request));
    }

    @GetMapping("/{feedbackId}")
    public ResponseEntity<?> getFeedbackDetail(@PathVariable String feedbackId) {
        String studentId = userContextHelper.getCurrentUserId();
        return Helper.createResponseEntity(feedbackService.getFeedbackDetail(studentId, feedbackId));
    }
}
