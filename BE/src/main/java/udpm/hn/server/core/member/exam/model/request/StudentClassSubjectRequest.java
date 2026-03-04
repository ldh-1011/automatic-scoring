package udpm.hn.server.core.member.exam.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StudentClassSubjectRequest extends PageableRequest {
    private String classSubjectCode;
    private String subjectCode;
    private String nameStudent;
    private String blockName;
    private String status;
    private String examId;
    private String examPaperCode;
    private String id;
}
