package udpm.hn.server.infrastructure.job.classSubject.model;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExportClassSubjectRequest {
    private String orderNumber;
    private String classSubjectCode;
    private String subjectCode;
    private String study;
    private String day;       // Giữ lại nếu cần debug
    private Long dayLong;     // ✅ Dùng để lưu millis
    private String staffCode;
    private String departmentCode;
    private String blockName;
    private String facilityName;
    private String facilityCode;
    private String semestersName;
    private List<ExportStudentRequest> student;

}
