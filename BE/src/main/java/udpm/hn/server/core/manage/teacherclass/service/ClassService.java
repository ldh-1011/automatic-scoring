package udpm.hn.server.core.manage.teacherclass.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import udpm.hn.server.core.manage.teacherclass.model.response.ClassDetailResponse;
import udpm.hn.server.core.manage.teacherclass.model.response.ClassListResponse;
import udpm.hn.server.infrastructure.constant.EntityStatus;

public interface ClassService {
    /**
     * Find all class subjects with pagination and filtering
     *
     * @param facilityId Filter by facility ID (optional)
     * @param status     Filter by status (0: Upcoming, 1: In Progress, 2:
     *                   Completed)
     * @param pageable   Pagination information
     * @return Page of ClassSubjectListResponse
     */
    Page<ClassListResponse> findAllClassSubjects(
            Long facilityId,
            EntityStatus status,
            String classSubjectCode,
            String subjectName,
            String blockId,
            Pageable pageable);

    /**
     * Find class subject by ID
     *
     * @param id Class subject ID
     * @return ClassSubjectListResponse if found, empty otherwise
     */
    ClassListResponse findClassSubjectById(String id) throws Exception;

    /**
     * Find class subject detail with students and assignments
     *
     * @param id Class subject ID
     * @return ClassSubjectDetailResponse with students and assignment statuses
     */
    ClassDetailResponse findClassSubjectDetailWithStudents(String id) throws Exception;

    java.util.List<udpm.hn.server.core.manage.teacherclass.model.response.BlockListResponse> getAllBlocks();
}
