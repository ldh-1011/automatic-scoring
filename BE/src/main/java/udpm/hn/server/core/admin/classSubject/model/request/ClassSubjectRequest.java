package udpm.hn.server.core.admin.classSubject.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClassSubjectRequest extends PageableRequest {

    private String keyword;

    private String facilityName;

    private String subjectCode;

    private String study;

    private String blockName;

    private String classSubjectCode;

    private String departmentName;
}
