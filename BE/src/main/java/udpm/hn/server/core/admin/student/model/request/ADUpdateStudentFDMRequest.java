package udpm.hn.server.core.admin.student.model.request;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ADUpdateStudentFDMRequest extends ADCreateStudentFDMRequest {

    private String idUpdateFacility;

    private String idUpdateDepartment;

    private String idUpdateMajor;
}
