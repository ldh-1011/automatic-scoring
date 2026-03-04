package udpm.hn.server.infrastructure.job.classSubject.upload.impl;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import udpm.hn.server.entity.*;
import udpm.hn.server.entity.Role;
import udpm.hn.server.infrastructure.constant.*;
import udpm.hn.server.infrastructure.job.classSubject.model.ExportClassSubjectRequest;
import udpm.hn.server.infrastructure.job.classSubject.model.ExportStudentRequest;
import udpm.hn.server.infrastructure.job.classSubject.repository.*;
import udpm.hn.server.infrastructure.job.classSubject.upload.FileUploadService;
import udpm.hn.server.repository.HistoryImportRepository;
import udpm.hn.server.utils.CodeGenerator;
import udpm.hn.server.utils.DateTimeUtil;
import udpm.hn.server.utils.SecurityUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Slf4j
@Service
public class FileUploadServiceImpl implements FileUploadService {

    @Autowired
    private ConfigSubjectRepository subjectRepository;
    @Autowired
    private ConfigStaffRepository staffRepository;
    @Autowired
    private ConfigBlockRepository blockRepository;
    @Autowired
    private ConfigFacilityRepository facilityRepository;
    @Autowired
    private ConfigDepartmentRepository departmentRepository;
    @Autowired
    private ConfigSemesterRepository semesterRepository;
    @Autowired
    private ConfigClassSubjectRepository classSubjectRepository;
    @Autowired
    private ConfigStudentRepository studentRepository;
    @Autowired
    private ConfigStudentClassSubjectRepository studentClassSubjectRepository;
    @Autowired
    private HistoryImportRepository historyImportRepository;
    @Autowired
    private ClassSubjectRoleRepository roleRepository;

    @Override
    public void save(InputStream file) throws IOException, InvalidFormatException {
        int successCount = 0;
        int failedCount = 0;

        Map<String, ClassSubject> classSubjectMap = new HashMap<>();
        Map<String, Set<String>> assignedStudentMap = new HashMap<>();

        try (Workbook workbook = WorkbookFactory.create(file)) {
            Sheet sheet = workbook.getSheetAt(0);

            if (sheet.getLastRowNum() < 1) {
                throw new IllegalArgumentException("File không có dữ liệu để import");
            }

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null)
                    continue;

                try {
                    ExportClassSubjectRequest item = new ExportClassSubjectRequest();
                    item.setClassSubjectCode(getString(row.getCell(1)));
                    item.setSubjectCode(getString(row.getCell(2)));
                    item.setStudy(getString(row.getCell(3)));
                    item.setDay(getString(row.getCell(4)));
                    item.setStaffCode(getString(row.getCell(5)));
                    item.setDepartmentCode(getString(row.getCell(6)));
                    item.setBlockName(getString(row.getCell(7)));
                    item.setFacilityName(getString(row.getCell(8)));
                    item.setStudent(parseStudents(getString(row.getCell(9)), rowIndex));

                    ClassSubject cs = classSubjectMap.get(item.getClassSubjectCode());
                    if (cs == null) {
                        cs = mapToEntity(item);
                        if (cs != null) {
                            if (!classSubjectRepository.existsById(cs.getId())) {
                                classSubjectRepository.save(cs);
                            }
                            classSubjectMap.put(item.getClassSubjectCode(), cs);
                            assignedStudentMap.put(cs.getId(), new HashSet<>());
                        }
                    }

                    if (cs != null) {
                        assignStudents(cs, item.getStudent(), assignedStudentMap);
                        log.info("✅ Đã xử lý lớp: {}", cs.getClassSubjectCode());
                        successCount++;
                    } else {
                        failedCount++;
                    }

                } catch (Exception e) {
                    failedCount++;
                    log.error("❌ Lỗi dòng {}: {}", rowIndex, e.getMessage(), e);
                }
            }

        } catch (Exception e) {
            log.error("❌ Lỗi đọc file Excel: {}", e.getMessage(), e);
            throw e;
        }

        saveImportHistory(successCount, failedCount);
    }

    private void saveImportHistory(int successCount, int failedCount) {
        String email = SecurityUtils.getCurrentUserEmail();
        String userId = SecurityUtils.getCurrentUserId();

        if (email == null || userId == null) {
            log.warn("Không thể lưu lịch sử import: email hoặc userId null");
            return;
        }

        // ✅ Tìm staff theo email FPT
        Optional<Staff> staffOpt = staffRepository.findByEmailFpt(email);
        Staff staff = staffOpt.orElse(null);

        List<String> roleCodes = SecurityUtils.getCurrentUserRoles();
        String firstRoleCode = roleCodes.isEmpty() ? null : roleCodes.get(0);

        Role role = null;
        if (firstRoleCode != null) {
            List<Role> roles = roleRepository.findByCode(firstRoleCode);
            if (!roles.isEmpty()) {
                role = roles.get(0);
            }
        }

        HistoryImport history = new HistoryImport();
        history.setId(CodeGenerator.generateRandomCode());
        history.setStaff(staff); // ← Không null nếu staff tìm thấy
        history.setEmail(email);
        history.setRole(role); // ← Không null nếu role tìm thấy
        history.setFileName("lop_mon_" + System.currentTimeMillis() + ".xlsx");
        history.setType(LogType.SUCCESS);
        history.setLogFileType(LogFileType.CLASS_SUBJECT);
        history.setMessage("Import lớp môn: thành công " + successCount + ", thất bại " + failedCount);

        historyImportRepository.save(history);

        log.info("📥 Đã lưu lịch sử import cho email: {}, role: {}, staffId: {}", email, firstRoleCode,
                staff != null ? staff.getId() : "null");
    }

    private ClassSubject mapToEntity(ExportClassSubjectRequest item) {
        try {
            List<Subject> subjects = subjectRepository.findAllBySubjectCode(item.getSubjectCode());
            if (subjects.isEmpty())
                return handleError("Không tồn tại môn học", item);

            List<Facility> facilities = facilityRepository.findAllByName(item.getFacilityName());
            if (facilities.isEmpty())
                return handleError("Không tồn tại cơ sở", item);

            List<Staff> staffList = staffRepository.findAllByCodeAndStatus(item.getStaffCode(), EntityStatus.ACTIVE);
            if (staffList.isEmpty())
                return handleError("Không tồn tại giảng viên", item);

            String[] parts = item.getBlockName().split(" - ");
            if (parts.length < 3)
                return handleError("Sai định dạng block", item);

            String blockStr = parts[0].trim();
            String yearStr = parts[1].trim();
            String semesterStr = parts[2].trim();

            List<Semester> semesters = semesterRepository.findAllBySemesterNameAndYearAndStatus(
                    SemesterName.valueOf(semesterStr.toUpperCase()),
                    Integer.parseInt(yearStr),
                    EntityStatus.ACTIVE);
            if (semesters.isEmpty())
                return handleError("Không tìm thấy kỳ học", item);

            List<Block> blocks = blockRepository.findAllByNameAndSemester(BlockName.valueOf(blockStr),
                    semesters.get(0));
            if (blocks.isEmpty())
                return handleError("Không tìm thấy block", item);

            Block block = blocks.get(0);

            Long studyDate = DateTimeUtil.parseStringToLong(item.getDay());
            if (studyDate == null || studyDate < block.getStartTime() || studyDate > block.getEndTime()) {
                return handleError("Ngày học nằm ngoài thời gian của block", item);
            }

            List<Department> departments = departmentRepository.findNameByCode(item.getDepartmentCode());
            Department department = departments.isEmpty() ? null : departments.get(0);

            List<ClassSubject> list = classSubjectRepository.findAllByClassSubjectCodeAndBlockAndFacilityAndSubject(
                    item.getClassSubjectCode(), block, facilities.get(0), subjects.get(0));

            ClassSubject cs;
            if (list.isEmpty()) {
                cs = new ClassSubject();
                cs.setId(CodeGenerator.generateRandomCode());
            } else {
                // nếu có nhiều hơn 1 bản ghi thì lấy bản ghi đầu tiên
                if (list.size() > 1) {
                    log.warn("⚠ Có nhiều hơn 1 ClassSubject trùng key [{}], lấy bản ghi đầu tiên",
                            item.getClassSubjectCode());
                }
                cs = list.get(0);
            }

            // ✅ Chuẩn hóa study (CA1, ca1, Ca1 đều nhận)
            study shift = study.fromString(item.getStudy());
            if (shift == null) {
                return handleError("Ca học không hợp lệ: " + item.getStudy(), item);
            }

            cs.setClassSubjectCode(item.getClassSubjectCode());
            cs.setBlock(block);
            cs.setDay(studyDate);
            cs.setStudy(shift);
            cs.setStatus(EntityStatus.ACTIVE);
            cs.setSubject(subjects.get(0));
            cs.setFacility(facilities.get(0));
            cs.setStaff(staffList.get(0));

            return cs;

        } catch (Exception e) {
            log.error("Lỗi xử lý bản ghi {}: {}", item.getClassSubjectCode(), e.getMessage(), e);
            return null;
        }
    }

    private void assignStudents(ClassSubject cs, List<ExportStudentRequest> students,
            Map<String, Set<String>> assignedStudentMap) {
        if (students == null)
            return;

        String classId = cs.getId();
        Set<String> cachedStudents = assignedStudentMap.getOrDefault(classId, new HashSet<>());

        for (ExportStudentRequest s : students) {
            Optional<Student> studentOpt = studentRepository.findStudentByCode(s.getStudentCode());
            if (studentOpt.isEmpty()) {
                log.warn("Không tìm thấy sinh viên: {} - {}", s.getStudentCode(), s.getStudentName());
                continue;
            }

            Student student = studentOpt.get();
            String studentId = student.getId();

            if (cachedStudents.contains(studentId)) {
                log.debug("ℹ Bỏ qua sinh viên {} đã được gán trước đó", student.getCode());
                continue;
            }

            // ✅ Chỉ check trùng ca học này
            boolean existsInSameClass = studentClassSubjectRepository
                    .existsStudentInSameClassSubject(studentId, classId);

            if (existsInSameClass) {
                log.warn("⚠ Sinh viên {} đã có trong ca học {}", student.getCode(), cs.getClassSubjectCode());
                continue;
            }

            StudentClassSubject scs = new StudentClassSubject();
            scs.setId(CodeGenerator.generateRandomCode());
            scs.setStudent(student);
            scs.setClassSubject(cs);
            scs.setStatus(EntityStatus.ACTIVE);
            studentClassSubjectRepository.save(scs);

            cachedStudents.add(studentId);
            log.info("✅ Gán sinh viên {} vào lớp {}", student.getCode(), cs.getClassSubjectCode());
        }

        assignedStudentMap.put(classId, cachedStudents);
    }

    private List<ExportStudentRequest> parseStudents(String raw, int rowIndex) {
        List<ExportStudentRequest> result = new ArrayList<>();
        if (raw == null || raw.isBlank())
            return result;

        String[] entries = raw.split(";");
        for (String entry : entries) {
            String[] parts = entry.split("\\|");
            if (!parts[0].trim().isEmpty()) {
                ExportStudentRequest s = new ExportStudentRequest();
                s.setStudentCode(parts[0].trim());
                s.setStudentName(parts.length > 1 ? parts[1].trim() : null);
                s.setEmail(parts.length > 2 ? parts[2].trim() : null);
                result.add(s);
            } else {
                log.warn("⚠️ Dòng {}, entry sinh viên không hợp lệ: {}", rowIndex, entry);
            }
        }
        return result;
    }

    private String getString(Cell cell) {
        if (cell == null)
            return null;

        if (cell.getCellTypeEnum() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            // Nếu là kiểu ngày
            Date date = cell.getDateCellValue();
            return String.valueOf(date.getTime()); // epoch milli
        } else {
            cell.setCellType(Cell.CELL_TYPE_STRING);
            return cell.getStringCellValue().trim();
        }
    }

    private ClassSubject handleError(String message, ExportClassSubjectRequest item) {
        log.warn("❌ {} - [{}]", message, item.getClassSubjectCode());
        return null;
    }
}