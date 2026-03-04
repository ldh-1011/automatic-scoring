package udpm.hn.server.core.permitall.notification.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.permitall.notification.dto.MemberNotificationDto;
import udpm.hn.server.core.permitall.notification.repository.PerMemberNotificationRepository;
import udpm.hn.server.core.permitall.notification.service.MemberNotificationService;
import udpm.hn.server.entity.MemberNotification;
import udpm.hn.server.repository.NotificationRepository;

@Service
@RequiredArgsConstructor
public class MemberNotificationServiceImpl implements MemberNotificationService {

    private final PerMemberNotificationRepository perMemberNotificationRepository;
    private final NotificationRepository notificationRepository;

    @Override
    public Page<MemberNotificationDto> getAllNotifications(String memberId, Pageable pageable) {
        return perMemberNotificationRepository.findByMemberId(memberId, pageable)
                .map(this::mapToDto);
    }

    @Override
    public void updateNotificationStatus(String notificationId) {
        MemberNotification notification = perMemberNotificationRepository.findById(notificationId)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found"));
        // Update status logic here if needed
        perMemberNotificationRepository.save(notification);
    }

    private MemberNotificationDto mapToDto(MemberNotification memberNotification) {
        MemberNotificationDto dto = new MemberNotificationDto();
        dto.setId(memberNotification.getId());
        dto.setContent(memberNotification.getContent());
        dto.setUrl(memberNotification.getUrl());
        dto.setCreatedDate(memberNotification.getCreatedDateTime());
        return dto;
    }
}
