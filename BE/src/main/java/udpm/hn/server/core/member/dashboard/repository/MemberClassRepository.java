package udpm.hn.server.core.member.dashboard.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import udpm.hn.server.core.member.dashboard.model.response.MemberClassListResponse;
import udpm.hn.server.entity.ClassSubject;
import udpm.hn.server.core.member.dashboard.model.response.MemberClassDetailResponse;
import udpm.hn.server.core.member.dashboard.model.response.MemberJoinedClassResponse;

import java.util.List;

@Repository
public interface MemberClassRepository extends JpaRepository<ClassSubject, String> {

    @Query(value = """
            SELECT
                ROW_NUMBER() OVER (ORDER BY cs.created_date DESC) AS orderNumber,
                cs.id AS id,
                cs.class_subject_code AS classCode,
                CONCAT(sb.subject_code, ' - ', sb.name) AS className
            FROM class_subject cs
            JOIN subject sb ON cs.id_subject = sb.id
            ORDER BY cs.created_date DESC
            """, countQuery = "SELECT COUNT(*) FROM class_subject", nativeQuery = true)
    Page<MemberClassListResponse> listAllClasses(Pageable pageable);

    @Query(value = """
            SELECT
                ROW_NUMBER() OVER (ORDER BY cs.created_date DESC) AS orderNumber,
                cs.id AS id,
                cs.class_subject_code AS classCode,
                CONCAT(sb.subject_code, ' - ', sb.name) AS className
            FROM class_subject cs
            JOIN subject sb ON cs.id_subject = sb.id
            WHERE NOT EXISTS (
                SELECT 1
                FROM student_class_subject scs
                WHERE scs.id_class_subject = cs.id
                AND scs.id_student = :studentId
            )
            ORDER BY cs.created_date DESC
            """, countQuery = """
                SELECT COUNT(*)
                FROM class_subject cs
                WHERE NOT EXISTS (
                    SELECT 1
                    FROM student_class_subject scs
                    WHERE scs.id_class_subject = cs.id
                    AND scs.id_student = :studentId
                )
            """, nativeQuery = true)
    Page<MemberClassListResponse> listAvailableClasses(@Param("studentId") String studentId, Pageable pageable);

    @Query(value = """
            SELECT
                cs.id AS id,
                cs.class_subject_code AS classCode,
                CONCAT(sb.subject_code, ' - ', sb.name) AS className,
                CASE
                    WHEN scs.submission_date IS NULL THEN 1  -- Đang học (chưa nộp bài)
                    WHEN scs.submission_date IS NOT NULL THEN 2  -- Đã nộp bài
                    ELSE 0  -- Trạng thái mặc định (không xác định)
                END AS status
            FROM class_subject cs
            JOIN subject sb ON cs.id_subject = sb.id
            JOIN student_class_subject scs ON scs.id_class_subject = cs.id
            WHERE scs.id_student = :studentId
            ORDER BY cs.created_date DESC
            """, countQuery = """
                SELECT COUNT(*)
                FROM student_class_subject scs
                WHERE scs.id_student = :studentId
            """, nativeQuery = true)
    Page<MemberJoinedClassResponse> listJoinedClasses(@Param("studentId") String studentId, Pageable pageable);

    @Query(value = """
            SELECT
                cs.id AS id,
                cs.class_subject_code AS classCode,
                sb.subject_code AS subjectCode,
                sb.name AS subjectName,
                st.name AS staffName,
                CONCAT(b.name, ' - ', s.year, ' - ', s.name) AS blockName,
                f.name AS facilityName,
                s.name AS semesterName,
                s.year AS year,
                cs.study AS shift,
                cs.day AS day,
                cs.status AS status
            FROM class_subject cs
            JOIN subject sb ON cs.id_subject = sb.id
            JOIN staff st ON cs.id_staff = st.id
            JOIN block b ON cs.id_block = b.id
            JOIN semester s ON b.id_semester = s.id
            JOIN facility f ON cs.id_facility = f.id
            WHERE cs.id = :id
            """, nativeQuery = true)
    MemberClassDetailResponse getDetailById(String id);

    @Query(value = """
            SELECT CONCAT(s.name, ' ', s.year)
            FROM semester s
            ORDER BY s.start_time DESC
            """, nativeQuery = true)
    List<String> getSemesters();
}
