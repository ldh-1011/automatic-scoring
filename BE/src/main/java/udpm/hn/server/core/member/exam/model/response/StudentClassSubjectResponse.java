package udpm.hn.server.core.member.exam.model.response;

import java.time.LocalDateTime;

public interface StudentClassSubjectResponse {
    String getName();
    String getSubjectCode();
    String getClassSubjectId();
    String getClassSubjectCode();
    String getBlockName();
    String getExamFileUrl();
    String getAssignmentDate();
    LocalDateTime getSubmissionDate();
    Float getScore();
    String getExamId();
    String getExamPaperCode();
    String getId();
}
