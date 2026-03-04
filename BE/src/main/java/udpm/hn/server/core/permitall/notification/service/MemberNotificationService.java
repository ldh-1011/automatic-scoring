package udpm.hn.server.core.permitall.notification.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import udpm.hn.server.core.permitall.notification.dto.MemberNotificationDto;

public interface MemberNotificationService {
    Page<MemberNotificationDto> getAllNotifications(String memberId, Pageable pageable);
    void updateNotificationStatus(String notificationId);
}
