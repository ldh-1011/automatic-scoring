package udpm.hn.server.core.admin.staff.model.request;


import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class RoleStaffRequest {

    private String idRole;

    private String idStaff;

    private String codeRole;

    private String emailLogin ;

}
