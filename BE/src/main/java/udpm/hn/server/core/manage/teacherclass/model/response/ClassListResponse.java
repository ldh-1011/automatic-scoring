package udpm.hn.server.core.manage.teacherclass.model.response;

import java.time.LocalDateTime;

public interface ClassListResponse {
    String getClassSubjectId();
    String getClassSubjectCode();
    String getSubjectName();
    String getStudy();
    String getBlockSemesterName();
    String getFacilityName();
    Integer getStatus();
    Integer getStudentCount();
    
}
