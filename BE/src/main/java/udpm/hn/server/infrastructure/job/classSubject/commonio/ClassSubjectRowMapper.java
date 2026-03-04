package udpm.hn.server.infrastructure.job.classSubject.commonio;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.excel.RowMapper;
import org.springframework.batch.item.excel.support.rowset.RowSet;
import udpm.hn.server.infrastructure.job.classSubject.model.ExportClassSubjectRequest;
import udpm.hn.server.infrastructure.job.classSubject.model.ExportStudentRequest;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
public class ClassSubjectRowMapper implements RowMapper<ExportClassSubjectRequest> {

    @Override
    public ExportClassSubjectRequest mapRow(RowSet rowSet) {
        try {
            ExportClassSubjectRequest item = new ExportClassSubjectRequest();

            String[] currentRow = rowSet.getCurrentRow();
            if (currentRow == null || currentRow.length < 9) {
                log.error("❌ Dòng dữ liệu không hợp lệ (ít hơn 9 cột): {}", (Object) currentRow);
                return null;
            }

            item.setClassSubjectCode(getSafeString(rowSet.getColumnValue(1))); // Mã lớp học
            item.setSubjectCode(getSafeString(rowSet.getColumnValue(2)));      // Môn học
            item.setStudy(getSafeString(rowSet.getColumnValue(3)));            // Ca

            Object rawDay = rowSet.getColumnValue(4);                          // Ngày (Date hoặc số)
            item.setDay(getSafeString(rawDay));

            item.setStaffCode(getSafeString(rowSet.getColumnValue(5)));        // Giảng viên
            item.setDepartmentCode(getSafeString(rowSet.getColumnValue(6)));   // Bộ môn
            item.setBlockName(getSafeString(rowSet.getColumnValue(7)));        // Block
            item.setFacilityName(getSafeString(rowSet.getColumnValue(8)));     // Cơ sở

            if (currentRow.length >= 10) {
                String studentsRaw = rowSet.getColumnValue(9);
                log.info("📋 [{}] Danh sách sinh viên raw: {}", rowSet.getCurrentRow(), studentsRaw);

                if (studentsRaw != null && !studentsRaw.trim().isEmpty()) {
                    List<ExportStudentRequest> studentList = new ArrayList<>();
                    String[] studentEntries = studentsRaw.split(";");

                    for (String entry : studentEntries) {
                        String[] parts = entry.split("\\|");
                        if (parts.length >= 1 && !parts[0].trim().isEmpty()) {
                            ExportStudentRequest student = new ExportStudentRequest();
                            student.setStudentCode(parts[0].trim());
                            student.setStudentName(parts.length >= 2 ? parts[1].trim() : null);
                            student.setEmail(parts.length >= 3 ? parts[2].trim() : null);
                            studentList.add(student);
                        } else {
                            log.warn("⚠️ Dòng {}, entry sinh viên không hợp lệ: {}", rowSet.getCurrentRow(), entry);
                        }
                    }
                    item.setStudent(studentList);
                }
            }

            log.info("✅ Đã map dòng {}: [{} - {} - {} - {}]", rowSet.getCurrentRow(),
                    item.getClassSubjectCode(), item.getSubjectCode(), item.getBlockName(), item.getFacilityName());
            return item;

        } catch (Exception e) {
            log.error("❌ Lỗi khi đọc dòng {}: {}", rowSet.getCurrentRow(), e.getMessage(), e);
            return null;
        }
    }


    private String getSafeString(String value) {
        return value == null ? null : value.trim();
    }

    private String getSafeString(Object value) {
        if (value == null) return null;

        try {
            if (value instanceof String str) {
                return str.trim();
            }
            if (value instanceof Number num) {
                long timestamp = num.longValue();
                return new SimpleDateFormat("dd/MM/yyyy").format(new Date(timestamp));
            }
            if (value instanceof Date date) {
                return new SimpleDateFormat("dd/MM/yyyy").format(date);
            }
        } catch (Exception e) {
            log.warn("⚠️ Không parse được ngày Excel: {}", e.getMessage());
        }

        return value.toString(); // fallback
    }
}
