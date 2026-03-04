package udpm.hn.server.infrastructure.job.staff.commonio;

import com.nimbusds.jose.util.StandardCharset;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;

import udpm.hn.server.entity.MajorFacility;
import udpm.hn.server.entity.Staff;
import udpm.hn.server.entity.StaffMajorFacility;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.GlobalVariablesConstant;
import udpm.hn.server.infrastructure.constant.LogFileType;
import udpm.hn.server.infrastructure.job.staff.model.response.TransferStaffRole;
import udpm.hn.server.infrastructure.job.staff.model.request.StaffExcelRequest;
import udpm.hn.server.infrastructure.job.staff.repository.ConfigMajorFacilityCustomRepository;
import udpm.hn.server.infrastructure.job.staff.repository.ConfigStaffCustomRepository;
import udpm.hn.server.repository.StaffMajorFacilityRepository;
import udpm.hn.server.utils.HistoryLogUtils;
import udpm.hn.server.infrastructure.config.global.GlobalVariables;
import udpm.hn.server.utils.UserContextHelper;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
public class StaffProcessor implements ItemProcessor<StaffExcelRequest, TransferStaffRole> {

    @Setter
    private ConfigStaffCustomRepository staffCustomRepository;

    @Setter
    private ConfigMajorFacilityCustomRepository majorFacilityCustomRepository;

    @Setter
    private StaffMajorFacilityRepository staffMajorFacilityRepository;

    @Setter
    private HistoryLogUtils historyLogUtils;

    @Setter
    private GlobalVariables globalVariables;

    @Setter
    private UserContextHelper userContextHelper;

    private boolean isSuccessLogged = false;

    @Override
    public TransferStaffRole process(StaffExcelRequest item) throws Exception {
        log.info(
                "Processing staff record: Code={}, Name={}, EmailFpt={}, EmailFe={}, Major={}, Department={}, Facility={}",
                item.getStaffCode(), item.getName(), item.getEmailFpt(), item.getEmailFe(),
                item.getMajor(), item.getDepartment(), item.getFacility());

        if (isHeaderRow(item)) {
            log.info("Skipping header row: {}", item.getStaffCode());
            return null;
        }

        List<String> errors = new ArrayList<>();
        List<String> errorFields = new ArrayList<>();

        Optional<Staff> existingStaffOpt = staffCustomRepository.findByCodeAndStatus(item.getStaffCode(),
                EntityStatus.ACTIVE);
        if (existingStaffOpt.isPresent()) {
            errors.add("Đã tồn tại mã nhân viên: " + item.getStaffCode());
            errorFields.add(" - " + item.getStaffCode());
            logErrors(item, errors, errorFields);
            throw new RuntimeException("Dữ liệu không hợp lệ: " + errors.get(0));
        }

        if (!isValidStaffCode(item)) {
            String errorMsg = "";

            // Check staff code
            if (item.getStaffCode() == null || item.getStaffCode().trim().isEmpty()) {
                errorMsg += "Mã nhân viên không được để trống. ";
            } else {
                try {
                    Integer.parseInt(item.getStaffCode().trim());
                    errorMsg += "Mã nhân viên không được là số (có thể nhầm cột STT). ";
                } catch (NumberFormatException e) {
                    // Staff code is valid
                }
            }

            // Check FPT email
            if (item.getEmailFpt() == null || item.getEmailFpt().trim().isEmpty()) {
                errorMsg += "Email FPT không được để trống. ";
            } else {
                String fptEmail = item.getEmailFpt().trim().toLowerCase();
                if (!fptEmail.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    errorMsg += "Email FPT không đúng định dạng. ";
                } else if (!fptEmail.endsWith("@fpt.edu.vn") && !fptEmail.endsWith("@gmail.com")) {
                    errorMsg += "Email FPT phải kết thúc bằng @fpt.edu.vn hoặc @gmail.com. ";
                }
            }

            // Check FE email
            if (item.getEmailFe() == null || item.getEmailFe().trim().isEmpty()) {
                errorMsg += "Email FE không được để trống. ";
            } else {
                String feEmail = item.getEmailFe().trim().toLowerCase();
                if (!feEmail.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    errorMsg += "Email FE không đúng định dạng. ";
                } else if (!feEmail.endsWith("@fe.edu.vn") && !feEmail.endsWith("@gmail.com")) {
                    errorMsg += "Email FE phải kết thúc bằng @fe.edu.vn hoặc @gmail.com. ";
                }
            }

            errors.add(errorMsg.trim());
            errorFields.add(String.format("Mã NV: %s, Email FPT: %s, Email FE: %s",
                    item.getStaffCode() != null ? item.getStaffCode() : "(trống)",
                    item.getEmailFpt() != null ? item.getEmailFpt() : "(trống)",
                    item.getEmailFe() != null ? item.getEmailFe() : "(trống)"));

            logErrors(item, errors, errorFields);
            throw new RuntimeException("Dữ liệu không hợp lệ: " + errorMsg.trim());
        }

        // Validation cho department, major, facility - không bắt buộc nữa nhưng log
        // warning nếu thiếu
        if (item.getDepartment() == null || item.getDepartment().trim().isEmpty()) {
            log.warn("Department is empty for staff: {} - will create staff without department assignment",
                    item.getStaffCode());
        }

        if (item.getMajor() == null || item.getMajor().trim().isEmpty()) {
            log.warn("Major is empty for staff: {} - will create staff without major assignment", item.getStaffCode());
        }

        if (item.getFacility() == null || item.getFacility().trim().isEmpty()) {
            log.warn("Facility is empty for staff: {} - will create staff without facility assignment",
                    item.getStaffCode());
        }

        // Chỉ tạo StaffMajorFacility nếu có đủ thông tin
        StaffMajorFacility staffMajorFacility = null;
        if (item.getDepartment() != null && !item.getDepartment().trim().isEmpty() &&
                item.getMajor() != null && !item.getMajor().trim().isEmpty() &&
                item.getFacility() != null && !item.getFacility().trim().isEmpty()) {

            log.info("Looking up MajorFacility for: Department={}, Major={}, Facility={}",
                    item.getDepartment(), item.getMajor(), item.getFacility());

            Optional<MajorFacility> majorFacility = fetchMajorFacility(item.getDepartment(), item.getMajor(),
                    item.getFacility());
            if (majorFacility.isEmpty()) {
                log.warn(
                        "MajorFacility not found for: Department={}, Major={}, Facility={} - will create staff without department assignment",
                        item.getDepartment(), item.getMajor(), item.getFacility());
            } else {
                log.info("Found MajorFacility: {} for staff: {}", majorFacility.get().getId(), item.getStaffCode());
                staffMajorFacility = new StaffMajorFacility();
                staffMajorFacility.setStatus(EntityStatus.ACTIVE);
                staffMajorFacility.setMajorFacility(majorFacility.get());
            }
        }

        if (!errors.isEmpty()) {
            logErrors(item, errors, errorFields);
            throw new RuntimeException("Dữ liệu không hợp lệ: " + String.join("; ", errors));
        }

        Staff staff = existingStaffOpt.orElseGet(() -> createNewStaff(item));
        log.info("Successfully processed staff: {} - will assign to department: {} major: {} facility: {}",
                item.getStaffCode(), item.getDepartment(), item.getMajor(), item.getFacility());

        return new TransferStaffRole(staff, staffMajorFacility);
    }

    private boolean isHeaderRow(StaffExcelRequest item) {
        // Check if this looks like a header row based on common header patterns
        return "STT".equalsIgnoreCase(item.getStaffCode()) ||
                "Mã Nhân Viên".equalsIgnoreCase(item.getStaffCode()) ||
                "Họ và Tên".equalsIgnoreCase(item.getName()) ||
                "Email FPT".equalsIgnoreCase(item.getEmailFpt()) ||
                "Email FE".equalsIgnoreCase(item.getEmailFe()) ||
                "Chuyên ngành".equalsIgnoreCase(item.getMajor()) ||
                "Bộ môn".equalsIgnoreCase(item.getDepartment()) ||
                "Cơ sở".equalsIgnoreCase(item.getFacility());

    }

    private Optional<MajorFacility> fetchMajorFacility(String department, String major, String facility) {
        List<MajorFacility> majorFacilities = majorFacilityCustomRepository.getMajorFacilities(department, major,
                facility);
        return majorFacilities.isEmpty() ? Optional.empty() : Optional.of(majorFacilities.get(0));
    }

    private boolean isValidStaffCode(StaffExcelRequest item) {
        // Check if staff code is null or empty
        if (item.getStaffCode() == null || item.getStaffCode().trim().isEmpty()) {
            return false;
        }

        // Check if it's just a number (likely an STT/row number)
        try {
            Integer.parseInt(item.getStaffCode().trim());
            return false; // It's just a number, probably STT
        } catch (NumberFormatException e) {
            // Not a number, which is what we want for staff code
        }

        // Basic email format validation using regex
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        Pattern pattern = Pattern.compile(emailRegex);

        // Check both FPT and FE emails are present
        if (item.getEmailFpt() == null || item.getEmailFpt().trim().isEmpty() ||
                item.getEmailFe() == null || item.getEmailFe().trim().isEmpty()) {
            return false;
        }

        String fptEmail = item.getEmailFpt().trim().toLowerCase();
        String feEmail = item.getEmailFe().trim().toLowerCase();

        // Check if emails match the basic pattern
        if (!pattern.matcher(fptEmail).matches() || !pattern.matcher(feEmail).matches()) {
            return false;
        }

        // Check if FPT email ends with allowed domains (case insensitive)
        if (!fptEmail.endsWith("@fpt.edu.vn") && !fptEmail.endsWith("@gmail.com")) {
            return false;
        }

        // Check if FE email ends with allowed domains (case insensitive)
        if (!feEmail.endsWith("@fe.edu.vn") && !feEmail.endsWith("@gmail.com")) {
            return false;
        }

        return true;
    }

    private Staff createNewStaff(StaffExcelRequest item) {
        Staff newStaff = new Staff();
        newStaff.setId(UUID.randomUUID().toString());
        newStaff.setCode(item.getStaffCode());
        newStaff.setName(item.getName());
        newStaff.setEmailFpt(item.getEmailFpt());
        newStaff.setEmailFe(item.getEmailFe());
        newStaff.setStatus(EntityStatus.ACTIVE);
        return newStaff;
    }

    private void logErrors(StaffExcelRequest item, List<String> errors, List<String> errorFields) {
        String fileName = errorFields.stream().collect(Collectors.joining("_"));
        String errorContent;
        if (errors.stream().anyMatch(e -> e.contains("mã nhân viên"))) {
            errorContent = item.getName() + " - " + item.getEmailFpt() + ": " + String.join("; ", errors);
        } else if (errors.stream().anyMatch(e -> e.contains("Email không hợp lệ."))) {
            errorContent = item.getStaffCode() + " - " + item.getName() + ": " + String.join("; ", errors);
        } else {
            errorContent = item.getEmailFpt() + " - " + item.getStaffCode() + ": " + String.join("; ", errors);
        }

        logErrorRecordToCSV(fileName, errorContent);
        logErrorRecordToHistory(fileName, errorContent);
    }

    private void logSuccess() {
        if (isSuccessLogged) {
            return;
        }

        String successMessage = "Danh sách nhân viên đã được lưu";
        logErrorRecordToHistory("", successMessage);
        isSuccessLogged = true;
    }

    private void logErrorRecordToCSV(String fileName, String content) {
        String csvFilePath = "src/main/resources/staff-excel/log.csv";

        File file = new File(csvFilePath);
        boolean isNewFile = !file.exists();

        try (FileWriter writer = new FileWriter(csvFilePath, true);
                OutputStreamWriter out = new OutputStreamWriter(new FileOutputStream(csvFilePath, true),
                        StandardCharset.UTF_8)) {

            // Nếu là file mới, thêm BOM để Excel nhận diện UTF-8
            if (isNewFile) {
                out.write("\uFEFF");
            }

            out.write(content + "\n");
            out.flush(); // Đảm bảo dữ liệu được ghi vào file

        } catch (IOException e) {
            log.error("Failed to write error record to file: ", e);
        }
    }

    private void logErrorRecordToHistory(String fileName, String content) {
        historyLogUtils.logErrorRecord(
                content,
                fileName,
                (String) globalVariables.getGlobalVariable(GlobalVariablesConstant.CURRENT_USER_ID),
                LogFileType.STAFF);
    }
}