package udpm.hn.server.infrastructure.job.classSubject.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClassSubjectSearchParams {
    private String idBlock;

    private String idFacility;

    private String idSubject;

    private String idStaff;

    private Long date;

    private String study;

    private String classCode;
}
