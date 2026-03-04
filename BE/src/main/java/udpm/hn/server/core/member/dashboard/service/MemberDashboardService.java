package udpm.hn.server.core.member.dashboard.service;

import udpm.hn.server.core.common.base.ResponseObject;
import org.springframework.data.domain.Pageable;

public interface MemberDashboardService {

    ResponseObject<?> getOverviewStats(String studentId);

    ResponseObject<?> getAllClasses(String studentId, Pageable pageable);

    ResponseObject<?> joinClass(String studentId, String classSubjectId);

    ResponseObject<?> getClassDetail(String classSubjectId);

    ResponseObject<?> getJoinedClasses(String studentId, int page, int size);

    ResponseObject<?> getAssignmentsByClass(String studentId, String classSubjectId, int page, int size);

    ResponseObject<?> getSemesters();
}
