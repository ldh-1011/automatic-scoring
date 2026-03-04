package udpm.hn.server.core.member.dashboard.model.response;

public interface MemberClassDetailResponse {
    String getId();
    String getClassCode();
    String getSubjectCode();
    String getSubjectName();
    String getStaffName();
    String getBlockName();
    String getFacilityName();
    String getSemesterName();
    Integer getYear();
    String getStudy();
    Long getDay();
    Integer getStatus();
}
