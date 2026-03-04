package udpm.hn.server.core.admin.staff.model.request;


import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ADUpdateStaffFDMRequest extends ADCreateStaffFDM {

    private String idUpdateFacility;

    private String idUpdateDepartment;

    private String idUpdateMajor;

}
