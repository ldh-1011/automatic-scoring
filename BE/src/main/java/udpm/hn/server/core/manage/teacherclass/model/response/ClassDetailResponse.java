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
public class ClassDetailResponse {
    private String classSubjectId;
    private String classSubjectCode;
    private String subjectName;
    private String study;
    private String blockSemesterName;
    private String facilityName;
    private Integer status;
    private List<StudentInfo> enrolledStudents;
    private List<StudentInfo> nonEnrolledStudents;
}

