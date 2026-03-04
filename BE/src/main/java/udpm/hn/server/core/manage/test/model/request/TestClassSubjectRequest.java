package udpm.hn.server.core.manage.test.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import udpm.hn.server.core.common.base.PageableRequest;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestClassSubjectRequest extends PageableRequest {
    private String classSubjectCode;
    private String subjectId;
    private String facilityId;
    private String staffId;
    private Integer status;
    private String blockName;
    private String semesterName;
    private String study;
    private String blockSemesterName;
    private String subjectName;
    private Integer studentCount;
}