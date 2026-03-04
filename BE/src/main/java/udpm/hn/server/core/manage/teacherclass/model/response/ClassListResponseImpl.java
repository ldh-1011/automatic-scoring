package udpm.hn.server.core.manage.teacherclass.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ClassListResponseImpl implements ClassListResponse {
    private final String classSubjectId;
    private final String classSubjectCode;
    private final String subjectName;
    private final String study;
    private final String blockSemesterName;
    private final String facilityName;
    private final Integer status;
    private final Integer studentCount;
}
