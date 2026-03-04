package udpm.hn.server.core.manage.test.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateExamPaperResponse {
    private String examPaperId;
    private String examClassSubjectId;
    private String classSubjectId;
    private List<TestStudentClassSubjectRequest> addedStudents;
}
