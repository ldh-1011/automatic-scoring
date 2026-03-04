package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.MajorFacility;
import udpm.hn.server.entity.StudentRole;

@Repository
public interface StudentRoleRepository extends JpaRepository<StudentRole,String> {
}
