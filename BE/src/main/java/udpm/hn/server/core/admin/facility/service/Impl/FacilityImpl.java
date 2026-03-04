package udpm.hn.server.core.admin.facility.service.Impl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.facility.model.repository.FacilityRequest;
import udpm.hn.server.core.admin.facility.model.request.FacilityResponse;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.admin.facility.model.repository.CreateUpdateFacilityRequest;
import udpm.hn.server.core.admin.facility.repository.FacilityExtendRepository;
import udpm.hn.server.core.admin.facility.service.FacilityService;
import udpm.hn.server.entity.Facility;
import udpm.hn.server.infrastructure.config.dbgenerator.RoleGenerator;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;

import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class FacilityImpl implements FacilityService {

    private final RoleGenerator roleGenerator;

    private final FacilityExtendRepository facilityExtendRepository;

    @Override
    public ResponseObject<?> getAllFacility(FacilityRequest request) {
        Pageable pageable = Helper.createPageable(request, "createdDate");
        return new ResponseObject<>(
                PageableObject.of(facilityExtendRepository.getAllFacility(pageable, request)),
                HttpStatus.OK,
                "Lây cơ sở thành công"
        );
    }

    @Override
    public ResponseObject<?> createFacility(@Valid CreateUpdateFacilityRequest request) {
        // Check if facility name contains only whitespace
        String trimmedName = request.getFacilityName().trim();
        if (trimmedName.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên cơ sở không được chỉ chứa khoảng trắng");
        }

        List<Facility> facilityOptional = facilityExtendRepository.findAllByName(trimmedName);
        if (!facilityOptional.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Cơ sở đã tồn tại");
        }
        String cleanName = Helper.replaceManySpaceToOneSpace(request.getFacilityName());

        String code = Helper.generateCodeFromName(cleanName);
        Facility facility = new Facility();
        facility.setName(cleanName);
        facility.setCode(code);
        facility.setCreatedDate(System.currentTimeMillis());
        facility.setStatus(EntityStatus.ACTIVE);
        facilityExtendRepository.save(facility);
        roleGenerator.generate();
        return new ResponseObject<>(null, HttpStatus.CREATED, "Thêm cơ sở thành công");
    }

    @Override
    public ResponseObject<?> Update(@Valid CreateUpdateFacilityRequest request, String facilityId) {
        // Check if facility name contains only whitespace
        String trimmedName = request.getFacilityName().trim();
        if (trimmedName.isEmpty()) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên cơ sở không được chỉ chứa khoảng trắng");
        }

        if (facilityExtendRepository.existsByNameAndIdNot(trimmedName, facilityId)) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Cơ sở đã tồn tại");
        }
        Optional<Facility> facilityOptional = facilityExtendRepository.findById(facilityId);
        Facility facility = facilityOptional.get();
        facility.setCode(Helper.generateCodeFromName(request.getFacilityName().trim()));
        facility.setName(Helper.replaceManySpaceToOneSpace(request.getFacilityName().trim()));
        facility.setCreatedDate(facility.getCreatedDate());
        facility.setStatus(EntityStatus.ACTIVE);
        facilityExtendRepository.save(facility);
        roleGenerator.generate();
        return new ResponseObject<>(null, HttpStatus.CREATED, "Cập nhật thành công");
    }

    @Override
    public ResponseObject<?> changeFacilityStatus(String facilityId) {
        Optional<Facility> facilityOptional = facilityExtendRepository.findById(facilityId);
        Facility facility = facilityOptional.get();
        facility.setName(Helper.replaceManySpaceToOneSpace(facility.getName()));
        facility.setCreatedDate(facility.getCreatedDate());
        facility.setStatus(facility.getStatus() != EntityStatus.ACTIVE ? EntityStatus.ACTIVE : EntityStatus.INACTIVE);
        facilityExtendRepository.save(facility);
        roleGenerator.generate();
        return new ResponseObject<>(null, HttpStatus.CREATED, "Cập nhật thành công trạng thái");
    }

    @Override
    public ResponseObject<?> getDetailFacility(String facilityId) {

            return new ResponseObject<>(
                    facilityExtendRepository.getDetailFacility(facilityId),
                    HttpStatus.OK,
                    "Lấy thành công chi tiết co so"
            );

    }


}
