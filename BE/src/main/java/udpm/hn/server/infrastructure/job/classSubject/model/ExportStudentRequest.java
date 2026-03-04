package udpm.hn.server.infrastructure.job.classSubject.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExportStudentRequest {
    private String studentCode;
    private String studentName;
    private String email;
}
