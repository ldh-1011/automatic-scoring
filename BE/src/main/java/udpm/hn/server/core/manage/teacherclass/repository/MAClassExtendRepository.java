package udpm.hn.server.core.manage.teacherclass.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.manage.teacherclass.model.response.ClassListResponse;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.repository.ClassSubjectRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MAClassExtendRepository extends ClassSubjectRepository {

    // Update the repository interface
    @Query("""
                SELECT
                    cs.id AS classSubjectId,
                    cs.classSubjectCode AS classSubjectCode,
                    s.name AS subjectName,
                    CONCAT(cs.study) AS study,
                    CONCAT(b.name, ' - ', sem.semesterName, ' ', sem.year) AS blockSemesterName,
                    f.name AS facilityName,
                    CAST(cs.status AS INTEGER) AS status,
                    (SELECT COUNT(scs.id) FROM StudentClassSubject scs WHERE scs.classSubject.id = cs.id) AS studentCount
                FROM ClassSubject cs
                JOIN cs.subject s
                JOIN cs.block b
                JOIN b.semester sem
                JOIN cs.facility f
                WHERE (:facilityId IS NULL OR cs.facility.id = :facilityId)
                AND (:status IS NULL OR cs.status = :status)
                AND (:classCode IS NULL OR LOWER(cs.classSubjectCode) LIKE LOWER(CONCAT('%', :classCode,'%')))
                AND (:subjectName IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :subjectName,'%')))
                AND (:blockId IS NULL OR b.id = :blockId)
            """)
    Page<ClassListResponse> findClassSubjects(
            @Param("facilityId") Long facilityId,
            @Param("status") EntityStatus status,
            @Param("classCode") String classCode,
            @Param("subjectName") String subjectName,
            @Param("blockId") String blockId,
            Pageable pageable);

    @Query("""
                SELECT
                    cs.id AS classSubjectId,
                    cs.classSubjectCode AS classSubjectCode,
                    s.name AS subjectName,
                    CONCAT( cs.study) AS study,
                    CONCAT(b.name, ' - ', sem.semesterName, ' ', sem.year) AS blockSemesterName,
                    f.name AS facilityName,
                    CAST(cs.status AS INTEGER) AS status,
                    (SELECT COUNT(scs.id) FROM StudentClassSubject scs WHERE scs.classSubject.id = cs.id) AS studentCount
                FROM ClassSubject cs
                JOIN cs.subject s
                JOIN cs.block b
                JOIN b.semester sem
                JOIN cs.facility f
                WHERE cs.id = :id
            """)
    Optional<ClassListResponse> findClassSubjectById(@Param("id") String id);

    @Query("""
                SELECT DISTINCT
                    st.id AS studentId,
                    st.code AS studentCode,
                    st.name AS studentName,
                    CASE WHEN scs.id IS NOT NULL THEN true ELSE false END AS isEnrolled
                FROM Student st
                LEFT JOIN StudentClassSubject scs ON st.id = scs.student.id AND scs.classSubject.id = :classSubjectId
                ORDER BY st.code
            """)
    List<Object[]> findAllStudentsWithEnrollmentStatus(@Param("classSubjectId") String classSubjectId);

    @Query("""
                SELECT
                    a.id AS assignmentId,
                    ep.examPaperType AS assignmentName,
                    CASE
                        WHEN a.submittedAt IS NOT NULL THEN 'Đã nộp'
                        ELSE 'Chưa nộp'
                    END AS status,
                    a.submittedAt AS submittedDate
                FROM Assignment a
                JOIN a.examPaper ep
                WHERE a.classSubject.id = :classSubjectId
                    AND a.student.id = :studentId
                ORDER BY ep.examPaperType
            """)
    List<Object[]> findAssignmentsWithStatus(@Param("classSubjectId") String classSubjectId,
            @Param("studentId") String studentId);

    @Query("""
            SELECT
                b.id AS blockId,
                b.name AS blockName,
                s.semesterName AS semesterName,
                s.year AS year
            FROM Block b
            JOIN b.semester s
            ORDER BY s.year DESC, s.semesterName DESC, b.name DESC
            """)
    List<udpm.hn.server.core.manage.teacherclass.model.response.BlockListResponse> getAllBlocks();
}
