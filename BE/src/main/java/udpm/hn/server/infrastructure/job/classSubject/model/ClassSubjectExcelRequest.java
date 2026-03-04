package udpm.hn.server.infrastructure.job.classSubject.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClassSubjectExcelRequest {

    private int orderNumber;

    private String facilityName;

    private String blockName;

    private String classCode;

    private String subjectCode;

    private String date;

    private String staffCode;

}
