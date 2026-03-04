package udpm.hn.server.core.manage.regrading.model.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Setter
@Getter
public class RegradingStudentRequest extends PageableRequest {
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


}
