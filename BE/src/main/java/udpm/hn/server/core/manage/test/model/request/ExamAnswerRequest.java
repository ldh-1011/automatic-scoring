package udpm.hn.server.core.manage.test.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import udpm.hn.server.core.common.base.PageableRequest;

@Getter
@Setter
public class ExamAnswerRequest extends PageableRequest {
    private String id; // dùng khi update, có thể null khi create

    @NotBlank(message = "Mã đề thi (examId) không được để trống")
    private String examId;

    @NotBlank(message = "Số câu hỏi không được để trống")
    private String numberSentence; // varchar

    @NotBlank(message = "Đáp án không được để trống")
    private String correctAnswer;
}
