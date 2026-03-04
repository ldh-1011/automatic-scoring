package udpm.hn.server.core.manage.teacherclass.model.response;

import udpm.hn.server.core.common.base.HasOrderNumber;
import udpm.hn.server.core.common.base.IsIdentify;

public interface ClassResponse extends IsIdentify, HasOrderNumber {

    String getClassSubjectCode();

    String getSubjectCode();

    String getSubjectName();

    String getStudy();

    Long getDay();

    String getStaffCode();

    String getStaffName();

    String getBlockId();

    String getBlockName();

    String getSemesterName();

    Integer getYear();

}
