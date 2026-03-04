package udpm.hn.server.core.admin.facility.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.facility.model.repository.CreateUpdateFacilityRequest;
import udpm.hn.server.core.admin.facility.model.repository.FacilityRequest;
import udpm.hn.server.core.admin.facility.service.FacilityService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequestMapping(MappingConstants.API_ADMIN_FACILITY)
@RequiredArgsConstructor
public class FacilityController {
    private final FacilityService facilityService;

    @GetMapping
    public ResponseEntity<?> findAll(FacilityRequest request) {
        return Helper.createResponseEntity(facilityService.getAllFacility(request));
    }

    @PostMapping("/add")
    public ResponseEntity<?> create(@RequestBody CreateUpdateFacilityRequest request) {
        return Helper.createResponseEntity(facilityService.createFacility(request));
    }

    @PutMapping("/update/{facilityId}")
    public ResponseEntity<?> update(@PathVariable String facilityId, @RequestBody CreateUpdateFacilityRequest request) {
        return Helper.createResponseEntity(facilityService.Update(request, facilityId));
    }

    @PutMapping("/{facilityId}/change-status")
    public ResponseEntity<?> changeStatus(@PathVariable String facilityId){
        return Helper.createResponseEntity(facilityService.changeFacilityStatus(facilityId));
    }
    @GetMapping("/detail/{facilityId}")
    public ResponseEntity<?> findById(@PathVariable String facilityId) {
        return Helper.createResponseEntity(facilityService.getDetailFacility(facilityId));
    }


}
