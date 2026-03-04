package udpm.hn.server.core.admin.student.repository;

import udpm.hn.server.entity.Role;
import udpm.hn.server.repository.RoleRepository;

import java.util.List;
import java.util.Optional;

public interface ADRoleRepository extends RoleRepository {
    Optional<Role> findByCodeAndName(String code, String name);
}
