package udpm.hn.server.core.manage.regrading.model.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;
@Setter
@Getter
public class RegradingFeedbacktRequest extends PageableRequest {
    private String id;

    private String studentCode;

    private String studentName;

    private String examCode;

    private Double score;
    private String feedbackType;
    private String feedbackStatus;
    private String reason;
    private String feedbackId;
private Integer status;
}
