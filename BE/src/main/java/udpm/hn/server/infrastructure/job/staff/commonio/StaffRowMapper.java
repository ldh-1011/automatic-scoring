package udpm.hn.server.infrastructure.job.staff.commonio;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.excel.RowMapper;
import org.springframework.batch.item.excel.support.rowset.RowSet;
import udpm.hn.server.infrastructure.job.staff.model.request.StaffExcelRequest;

@Slf4j
public class StaffRowMapper implements RowMapper<StaffExcelRequest> {

    // @Override
    // public StaffExcelRequest mapRow(RowSet rowSet) {
    // try {
    // log.info("Mapping row at index: {}", rowSet.getCurrentRowIndex());
    //
    // StaffExcelRequest importExcelRequest = new StaffExcelRequest();
    // importExcelRequest.setOrderNumber(rowSet.getCurrentRowIndex());
    //
    // // Get actual number of columns in this row
    // int columnCount = 0;
    // try {
    // // Try to read each column until we hit an exception
    // while (true) {
    // rowSet.getColumnValue(columnCount);
    // columnCount++;
    // }
    // } catch (Exception e) {
    // // We've reached the end of columns for this row
    // log.debug("Row {} has {} columns", rowSet.getCurrentRowIndex(), columnCount);
    // }
    //
    // // Map columns based on actual availability
    // if (columnCount > 0)
    // importExcelRequest.setStaffCode(rowSet.getColumnValue(0)); // Column A -
    // Staff Code
    // if (columnCount > 1) importExcelRequest.setName(rowSet.getColumnValue(1)); //
    // Column B - Name
    // if (columnCount > 2)
    // importExcelRequest.setEmailFpt(rowSet.getColumnValue(2)); // Column C - Email
    // FPT
    // if (columnCount > 3) importExcelRequest.setEmailFe(rowSet.getColumnValue(3));
    // // Column D - Email FE
    // if (columnCount > 4) importExcelRequest.setMajor(rowSet.getColumnValue(4));
    // // Column E - Major
    // if (columnCount > 5)
    // importExcelRequest.setDepartment(rowSet.getColumnValue(5)); // Column F -
    // Department
    // if (columnCount > 6)
    // importExcelRequest.setFacility(rowSet.getColumnValue(6)); // Column G -
    // Facility
    //
    // log.info("Mapped staff: Code='{}', Name='{}', EmailFpt='{}', EmailFe='{}',
    // Major='{}', Department='{}', Facility='{}'",
    // importExcelRequest.getStaffCode(), importExcelRequest.getName(),
    // importExcelRequest.getEmailFpt(),
    // importExcelRequest.getEmailFe(), importExcelRequest.getMajor(),
    // importExcelRequest.getDepartment(),
    // importExcelRequest.getFacility());
    //
    // return importExcelRequest;
    // } catch (Exception e) {
    // log.error("Error mapping row at index {}: {}", rowSet.getCurrentRowIndex(),
    // e.getMessage(), e);
    // return null;
    // }
    // }
    @Override
    public StaffExcelRequest mapRow(RowSet rowSet) {
        try {
            StaffExcelRequest importExcelRequest = new StaffExcelRequest();

            // Parse STT (cột 0)
            String sttString = safeGetColumn(rowSet, 0);
            try {
                if (sttString != null && !sttString.isEmpty()) {
                    importExcelRequest.setOrderNumber(Integer.parseInt(sttString));
                } else {
                    importExcelRequest.setOrderNumber(rowSet.getCurrentRowIndex());
                }
            } catch (NumberFormatException e) {
                importExcelRequest.setOrderNumber(rowSet.getCurrentRowIndex());
            }

            // Map các cột còn lại tương ứng
            importExcelRequest.setStaffCode(safeGetColumn(rowSet, 1)); // Mã Nhân Viên
            importExcelRequest.setName(safeGetColumn(rowSet, 2)); // Họ và Tên
            importExcelRequest.setEmailFpt(safeGetColumn(rowSet, 3)); // Email FPT
            importExcelRequest.setEmailFe(safeGetColumn(rowSet, 4)); // Email FE
            importExcelRequest.setMajor(safeGetColumn(rowSet, 5)); // Chuyên ngành
            importExcelRequest.setDepartment(safeGetColumn(rowSet, 6)); // Bộ môn
            importExcelRequest.setFacility(safeGetColumn(rowSet, 7)); // Cơ sở

            return importExcelRequest;

        } catch (Exception e) {
            log.error("Error mapping row at index {}: {}", rowSet.getCurrentRowIndex(), e.getMessage(), e);
            return null;
        }
    }

    private String safeGetColumn(RowSet rowSet, int index) {
        try {
            return rowSet.getColumnValue(index);
        } catch (ArrayIndexOutOfBoundsException e) {
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
