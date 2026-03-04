package udpm.hn.server.core.admin.staff.model.request;


import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@ToString
@NoArgsConstructor
public class ADCreateStaffFDM {

    private String idStaffDetail;

    private String idFacility;

    private String idDepartment;

    private String idMajor;

    private String emailLogin ;

}


