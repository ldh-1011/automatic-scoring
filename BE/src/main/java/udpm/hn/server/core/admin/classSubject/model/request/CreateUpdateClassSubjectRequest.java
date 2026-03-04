        package udpm.hn.server.core.admin.classSubject.model.request;

        import jakarta.validation.constraints.NotBlank;
        import jakarta.validation.constraints.NotNull;
        import jakarta.validation.constraints.Size;
        import lombok.Getter;

        import java.util.List;

        @Getter
        @Size
        public class CreateUpdateClassSubjectRequest {
            @NotBlank(message = "Mã lớp môn không được để trống")
            private String classSubjectCode;


            @NotNull(message = "Ngày không được để trống")
            private Long day;

            @NotBlank(message = "Ca không được để trống")
            private String study;


            @NotBlank(message = "Mã môn không được để trống")
            private String subjectCode;

            @NotBlank(message = "Block không được để trống")
            private String blockId;

            @NotBlank(message = "Cơ sở được để trống")
            private String facility;

            @NotBlank(message = "Mã nhân viên không được để trống")
            private String staffCode;

            @Size(max = 40, message = "Không được thêm quá 40 sinh viên cùng lúc")
            private List<String> studentCodes;
        }
