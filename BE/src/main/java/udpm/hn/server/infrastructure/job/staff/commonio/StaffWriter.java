package udpm.hn.server.infrastructure.job.staff.commonio;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

import udpm.hn.server.entity.Staff;
import udpm.hn.server.entity.StaffMajorFacility;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.job.staff.model.response.TransferStaffRole;
import udpm.hn.server.infrastructure.job.staff.repository.ConfigStaffCustomRepository;
import udpm.hn.server.infrastructure.job.staff.repository.ConfigStaffMajorFacilityRepository;

@Slf4j
public class StaffWriter implements ItemWriter<TransferStaffRole> {

    @Setter
    private ConfigStaffCustomRepository staffCustomRepository;

    // @Setter(onMethod_ = {@Autowired})
    // private ConfigStaffRoleCustomRepository staffRoleCustomRepository;

    @Setter
    private ConfigStaffMajorFacilityRepository staffMajorFacilityRepository;

    @Override
    public void write(Chunk<? extends TransferStaffRole> chunk) throws Exception {
        int recordNumber = 0;
        log.info("Processing {} records in chunk", chunk.size());

        for (TransferStaffRole transferStaffRole : chunk) {
            recordNumber++;
            log.info("Processing record {}: Staff code: {}, Name: {}, EmailFpt: {}, EmailFe: {}",
                    recordNumber,
                    transferStaffRole.getStaff().getCode(),
                    transferStaffRole.getStaff().getName(),
                    transferStaffRole.getStaff().getEmailFpt(),
                    transferStaffRole.getStaff().getEmailFe());

            Staff savedStaff = saveOrUpdateStaff(transferStaffRole.getStaff());
            log.info("Saved staff with ID: {}", savedStaff.getId());

            // Chỉ tạo StaffMajorFacility nếu có thông tin department/major/facility
            if (transferStaffRole.getStaffMajorFacility() != null) {
                StaffMajorFacility savedStaffMajorFacility = saveStaffMajorFacility(savedStaff,
                        transferStaffRole.getStaffMajorFacility());
                log.info(
                        "Successfully processed record number {}: Saved Staff Major Facility - {} for staff: {}",
                        recordNumber, savedStaffMajorFacility.getId(), savedStaff.getCode());
            } else {
                log.info(
                        "Successfully processed record number {}: Staff {} created without department assignment",
                        recordNumber, savedStaff.getCode());
            }
        }
        log.info("Completed processing chunk with {} records", chunk.size());
    }

    private Staff saveOrUpdateStaff(Staff staff) {
        return staffCustomRepository
                .findByCodeAndStatus(staff.getCode(), EntityStatus.ACTIVE)
                .orElseGet(() -> staffCustomRepository.save(staff));
    }

    // private StaffRole saveStaffRole(Staff staff, Role role) {
    // StaffRole staffRole = new StaffRole();
    // staffRole.setStaff(staff);
    // staffRole.setRole(role);
    // staffRole.setId(UUID.randomUUID().toString());
    // staffRole.setStatus(EntityStatus.ACTIVE);
    // return staffRoleCustomRepository.save(staffRole);
    // }

    private StaffMajorFacility saveStaffMajorFacility(Staff staff, StaffMajorFacility staffMajorFacility) {
        staffMajorFacility.setStaff(staff);
        return staffMajorFacilityRepository.save(staffMajorFacility);
    }
}
