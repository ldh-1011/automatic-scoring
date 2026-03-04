package udpm.hn.server.core.admin.role.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.role.model.repository.RoleRequest;
import udpm.hn.server.core.admin.role.service.RoleService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequestMapping(MappingConstants.API_ADMIN_ROLE)
@RequiredArgsConstructor
public class RoleController {
    private final RoleService roleService;

    @GetMapping
    public ResponseEntity<?> findAll(@ModelAttribute RoleRequest request) {
        return Helper.createResponseEntity(roleService.getAllRole(request));
    }
}
