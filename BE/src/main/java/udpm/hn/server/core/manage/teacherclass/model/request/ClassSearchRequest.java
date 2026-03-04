package udpm.hn.server.core.manage.teacherclass.model.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class ClassSearchRequest extends PageableRequest {

    private String staffId;

    private String facilityId;

    private String blockId;

    private String subjectName;

    private String classCode;

}
