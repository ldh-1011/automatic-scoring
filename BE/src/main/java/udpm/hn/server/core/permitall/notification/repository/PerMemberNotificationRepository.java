package udpm.hn.server.core.permitall.notification.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.MemberNotification;
import udpm.hn.server.repository.MemberNotificationRepository;

@Repository
public interface PerMemberNotificationRepository extends MemberNotificationRepository {
    Page<MemberNotification> findByMemberId(String memberId, Pageable pageable);
}