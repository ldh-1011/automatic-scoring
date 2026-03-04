package udpm.hn.server.core.manage.teacherclass.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AssignmentInfo {
    private String assignmentId;
    private String assignmentName;
    private String status; // "Đã nộp" or "Chưa nộp"
    private String submittedDate;
}
