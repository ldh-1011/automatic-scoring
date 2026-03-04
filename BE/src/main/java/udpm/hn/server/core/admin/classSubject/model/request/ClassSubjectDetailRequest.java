package udpm.hn.server.core.admin.classSubject.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.server.core.admin.classSubject.model.response.ClassSubjectResponse;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClassSubjectDetailRequest {
    private ClassSubjectResponse classSubject;
    private List<StudentClassSubjectRequest> students;
}
