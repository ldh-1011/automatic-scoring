package udpm.hn.server.core.manage.result.model.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class ResultAssignmentRequest extends PageableRequest {

    private String id;

    private String studentCode;

    private String studentName;

    private String examCode;

    private Double score;

    private Integer status;
}
