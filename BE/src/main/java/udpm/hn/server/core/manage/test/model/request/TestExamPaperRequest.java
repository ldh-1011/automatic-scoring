package udpm.hn.server.core.manage.test.model.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import udpm.hn.server.core.common.base.PageableRequest;
import udpm.hn.server.infrastructure.constant.EntityStatus;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestExamPaperRequest extends PageableRequest {
    private String id;

    @NotBlank(message = "Mã bài thi không được để trống")
    @Size(min = 3, max = 20, message = "Mã bài thi phải từ 3-20 ký tự")
    @Pattern(regexp = "^[A-Z0-9_-]+$", message = "Mã bài thi chỉ chứa chữ in hoa, số, gạch ngang và gạch dưới")
    private String examPaperCode;

    @NotBlank(message = "Đường dẫn không được để trống")
    @Pattern(regexp = "^(https?|ftp)://[^\\s/$.?#].[^\\s]*$", message = "Đường dẫn phải là URL hợp lệ (http://, https:// hoặc ftp://)")
    private String path;

    private String examPaperId;

    private EntityStatus status;

    private String staffId;

    private String studentId;

    private String classSubjectCode;

    @NotNull(message = "Class Subject ID không được null")
    private String classSubjectId;

    @NotNull(message = "Danh sách sinh viên không được null")
    @NotEmpty(message = "Danh sách sinh viên không được rỗng")
    private List<@NotBlank(message = "Mã sinh viên không được rỗng") String> studentCodes;
}
