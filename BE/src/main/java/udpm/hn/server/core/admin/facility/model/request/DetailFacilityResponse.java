package udpm.hn.server.core.admin.facility.model.request;

import org.springframework.beans.factory.annotation.Value;
import udpm.hn.server.core.common.base.IsIdentify;

public interface DetailFacilityResponse extends IsIdentify {

    String getFacilityName();
}
