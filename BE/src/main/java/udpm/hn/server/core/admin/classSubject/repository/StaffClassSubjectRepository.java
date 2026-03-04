package udpm.hn.server.core.admin.classSubject.repository;

import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Staff;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.repository.FacilityRepository;
import udpm.hn.server.repository.StaffRepository;

import java.util.Optional;

@Repository
public interface StaffClassSubjectRepository extends StaffRepository {
    Optional<Staff> findByCodeAndStatus(String staffCode, EntityStatus status);
}
