package udpm.hn.server.core.admin.facility.model.request;

import udpm.hn.server.core.common.base.HasOrderNumber;
import udpm.hn.server.core.common.base.IsIdentify;

public interface FacilityResponse extends IsIdentify, HasOrderNumber {
    String getFacilityName();

    String getFacilityCode();

    Integer getFacilityStatus();

    Long getCreatedDate();
}
