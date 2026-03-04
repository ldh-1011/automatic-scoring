package udpm.hn.server.core.admin.role.model.request;

import udpm.hn.server.core.common.base.HasOrderNumber;
import udpm.hn.server.core.common.base.IsIdentify;

public interface RoleResponse extends IsIdentify, HasOrderNumber {
    String getRoleName();

    String getRoleCode();

    Integer getRoleStatus();

    String getFacilityName();

    Long getCreatedDate();
}
