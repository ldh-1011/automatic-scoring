package udpm.hn.server.infrastructure.job.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Staff;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.repository.StaffRepository;

import java.util.List;

@Repository
public interface ConfigStaffRepository extends StaffRepository {
    List<Staff> findAllByCodeAndStatus(String code, EntityStatus status);

    @Query(value = """
            SELECT code FROM staff WHERE status = 0
            """, nativeQuery = true)
    List<Staff> findByAllStaffCode(String staffCode);

    @Query(value = """
            SELECT code FROM staff WHERE status = 0;
            """, nativeQuery = true)
    List<String> findAllStatus();
}
