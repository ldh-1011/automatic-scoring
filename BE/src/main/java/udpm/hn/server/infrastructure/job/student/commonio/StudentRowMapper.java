package udpm.hn.server.infrastructure.job.student.commonio;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.excel.RowMapper;
import org.springframework.batch.item.excel.support.rowset.RowSet;
import org.springframework.stereotype.Component;
import udpm.hn.server.infrastructure.job.student.model.request.StudentExcelRequest;

@Slf4j
@Component
public class StudentRowMapper implements RowMapper<StudentExcelRequest> {

    @Override
    public StudentExcelRequest mapRow(RowSet rowSet) {
        try {
            StudentExcelRequest importExcelRequest = new StudentExcelRequest();
            importExcelRequest.setOrderNumber(rowSet.getCurrentRowIndex());
            importExcelRequest.setCode(getValueSafe(rowSet, 1));
            importExcelRequest.setName(getValueSafe(rowSet, 2));
            importExcelRequest.setEmail(getValueSafe(rowSet, 3));
            importExcelRequest.setMajor(getValueSafe(rowSet, 4));
            importExcelRequest.setDepartment(getValueSafe(rowSet, 5));
            importExcelRequest.setFacility(getValueSafe(rowSet, 6));
            log.info(importExcelRequest.toString() + " mapped successfully");
            return importExcelRequest;
        } catch (Exception e) {
            log.error("Error mapping row " + rowSet.getCurrentRowIndex(), e);
            return null;
        }
    }

    private String getValueSafe(RowSet rowSet, int index) {
        try {
            String val = rowSet.getColumnValue(index);
            return val != null ? val : "";
        } catch (Exception e) {
            return "";
        }
    }
}
