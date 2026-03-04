package udpm.hn.server.core.manage.teacherclass.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StudentInfo {
    private String studentId;
    private String studentCode;
    private String studentName;
    private List<AssignmentInfo> assignments;
    private boolean isEnrolled;
}
