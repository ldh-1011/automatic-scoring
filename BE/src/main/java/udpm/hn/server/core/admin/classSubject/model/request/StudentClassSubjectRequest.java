package udpm.hn.server.core.admin.classSubject.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StudentClassSubjectRequest {
    private String studentCode;
    private String fullName;
    private String email;
}
