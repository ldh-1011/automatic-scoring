package udpm.hn.server.core.admin.facility.service;

import jakarta.validation.Valid;
import udpm.hn.server.core.admin.facility.model.repository.CreateUpdateFacilityRequest;
import udpm.hn.server.core.admin.facility.model.repository.FacilityRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface FacilityService {
    ResponseObject<?> getAllFacility(FacilityRequest request);

    ResponseObject<?> createFacility(CreateUpdateFacilityRequest request);

    ResponseObject<?> Update(@Valid CreateUpdateFacilityRequest request, String facilityId);

    ResponseObject<?> changeFacilityStatus(String facilityId);
    ResponseObject<?> getDetailFacility(String facilityId);
}
