package udpm.hn.server.core.admin.classSubject.model.request;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import udpm.hn.server.entity.ClassSubject;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ClassSubjectWithStudentsResponse {
    private ClassSubject classSubject;
    private List<StudentClassSubjectRequest> students;
}

