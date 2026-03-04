package udpm.hn.server.core.manage.result.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import udpm.hn.server.core.common.base.PageableRequest;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResultAssignmentDetailRequest extends PageableRequest {
    private String assignmentId;

    private Integer numberSentence;

    private String studentCode;
}
