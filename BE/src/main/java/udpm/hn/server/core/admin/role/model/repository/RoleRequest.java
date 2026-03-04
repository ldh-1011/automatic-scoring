package udpm.hn.server.core.admin.role.model.repository;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleRequest extends PageableRequest {
    private String name;
    private String facilityName;
}
