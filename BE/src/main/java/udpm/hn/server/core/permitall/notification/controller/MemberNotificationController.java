package udpm.hn.server.core.permitall.notification.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.permitall.notification.dto.MemberNotificationDto;
import udpm.hn.server.core.permitall.notification.service.MemberNotificationService;

@RestController
@RequestMapping("/api/v1/member/notification-member")
@RequiredArgsConstructor
public class MemberNotificationController {
    private final MemberNotificationService notificationService;
    private final ResponseObject responseObject;

    @GetMapping("/get-all")
    public ResponseEntity<ResponseObject<PageableObject<MemberNotificationDto>>> getAllNotifications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam String idMember) {

        Pageable pageable = PageRequest.of(page - 1, size);
        Page<MemberNotificationDto> notifications = notificationService.getAllNotifications(idMember, pageable);
        PageableObject<MemberNotificationDto> response = new PageableObject<>(notifications);
        
        return ResponseEntity.ok(responseObject.success(response, "Success"));
    }

    @PutMapping("/update-status/{id}")
    public ResponseEntity<ResponseObject> updateNotificationStatus(@PathVariable String id) {
        notificationService.updateNotificationStatus(id);
        return ResponseEntity.ok(responseObject.success("Notification status updated successfully"));
    }
}