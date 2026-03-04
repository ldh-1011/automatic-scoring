package udpm.hn.server.core.admin.role.service;

import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.admin.role.model.repository.RoleRequest;

public interface RoleService {
    ResponseObject<?> getAllRole(RoleRequest request);
}
