package udpm.hn.server.core.admin.role.service.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.admin.role.model.repository.RoleRequest;
import udpm.hn.server.core.admin.role.repository.RoleExtendRepository;
import udpm.hn.server.core.admin.role.service.RoleService;
import udpm.hn.server.infrastructure.config.dbgenerator.RoleGenerator;
import udpm.hn.server.utils.Helper;


@Service
@RequiredArgsConstructor
public class RoleImpl implements RoleService {

    private final RoleGenerator roleGenerator;

    private final RoleExtendRepository roleExtendRepository;

    @Override
    public ResponseObject<?> getAllRole(RoleRequest request) {
        Pageable pageable = Helper.createPageable(request, "createdDate");
        return new ResponseObject<>(
                PageableObject.of(roleExtendRepository.getAllRole(pageable, request)),
                HttpStatus.OK,
                "Lây chức vụ thành công"
        );
    }
}
