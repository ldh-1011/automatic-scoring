package udpm.hn.server.core.admin.classSubject.model.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class ClassSubjectDetailViewResponse {
    private String classSubjectCode;
    private String subjectName;
    private String shift;
    private String facilityName;
    private String blockSemesterName;
    private Integer status;
    private List<EnrolledStudentDTO> enrolledStudents;
    private List<EnrolledStudentDTO> nonEnrolledStudents;

    @Data
    @Builder
    public static class EnrolledStudentDTO {
        private String studentId;
        private String studentCode;
        private String studentName;
        private List<AssignmentDTO> assignments;
    }

    @Data
    @Builder
    public static class AssignmentDTO {
        private String assignmentId;
        private String assignmentName;
        private String status;
    }
}
