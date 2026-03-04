package udpm.hn.server.core.manage.regrading.model.request;

import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;
@Getter
@Setter
public class RegradingUpdateRequest extends PageableRequest {
    private String id;
    private String specificQuestions;
    private Float newScore;
    private String  staffResponse;
}
