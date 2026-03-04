package udpm.hn.server.infrastructure.job.classSubject.repository;

import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Role;
import udpm.hn.server.repository.RoleRepository;

import java.util.List;

@Repository
public interface ClassSubjectRoleRepository extends RoleRepository {
    List<Role> findByCode(String code);
}
