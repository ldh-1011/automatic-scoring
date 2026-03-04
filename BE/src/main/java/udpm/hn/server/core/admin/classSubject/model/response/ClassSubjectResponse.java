package udpm.hn.server.core.admin.classSubject.model.response;

import udpm.hn.server.core.common.base.HasOrderNumber;
import udpm.hn.server.core.common.base.IsIdentify;

public interface ClassSubjectResponse extends IsIdentify , HasOrderNumber {
    String getClassSubjectCode();
    String getSubjectCode();
    String getSubjectName();
    String getShift();
    Long getDay();
    String getStaffCode();
    String getStaffName();
    String getBlockId();
    String getBlockName();
    String getFacility();
    String getSemesterName();
    Integer getYear();
    String getDepartmentCode();
    String getDepartmentId();
    String getFacilityId();
    String getFacilityName();
    Long getOrderNumber();
    String getStudent();

}