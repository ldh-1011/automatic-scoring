package udpm.hn.server.core.admin.classSubject.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.classSubject.model.request.ClassSubjectRequest;
import udpm.hn.server.core.admin.classSubject.model.response.ClassSubjectResponse;
import udpm.hn.server.entity.*;
import udpm.hn.server.infrastructure.constant.study;
import udpm.hn.server.repository.ClassSubjectRepository;

import java.util.Optional;

@Repository
public interface ClassSubjectExtendRepository extends ClassSubjectRepository {

    @Query(value = """
                SELECT
                        ROW_NUMBER() OVER (ORDER BY cs.created_date DESC) AS orderNumber,
                        cs.id AS id,
                        cs.class_subject_code AS classSubjectCode,
                        sb.subject_code AS subjectCode,
                        sb.name AS subjectName,
                        cs.study AS shift,
                        cs.day AS day,
                        st.code AS staffCode,
                        st.name AS staffName,
                        b.id AS blockId,
                        CONCAT(b.name, ' - ', s.year, ' - ', s.name) AS blockName,
                        f.name AS facility,
                        s.name AS semesterName,
                        s.year AS year,
                        dp.code AS departmentCode,
                        dp.id AS departmentId
                    FROM class_subject cs
                    JOIN subject sb ON cs.id_subject = sb.id
                    JOIN staff st ON cs.id_staff = st.id
                    JOIN block b ON cs.id_block = b.id
                    JOIN semester s ON b.id_semester = s.id
                    JOIN facility f ON cs.id_facility = f.id
                    JOIN department dp ON sb.id_department = dp.id
                WHERE
                    (:#{#req.keyword} IS NULL 
                        OR sb.name LIKE CONCAT('%', :#{#req.keyword}, '%')
                        OR st.name LIKE CONCAT('%', :#{#req.keyword}, '%')
                        OR cs.class_subject_code LIKE CONCAT('%', :#{#req.keyword}, '%'))
                    AND (:#{#req.facilityName} IS NULL OR f.name = :#{#req.facilityName})
                    AND (:#{#req.subjectCode} IS NULL OR sb.subject_code = :#{#req.subjectCode})
                    AND (:#{#req.study} IS NULL OR cs.study = :#{#req.study})
                    AND (:#{#req.blockName} IS NULL OR b.name LIKE CONCAT('%', :#{#req.blockName}, '%'))
                    AND (:#{#req.departmentName} IS NULL OR dp.name = :#{#req.departmentName})
                ORDER BY cs.created_date DESC
            """,
            countQuery = """
                        SELECT COUNT(*)
                        FROM class_subject cs
                        JOIN subject sb ON cs.id_subject = sb.id
                        JOIN staff st ON cs.id_staff = st.id
                        JOIN block b ON cs.id_block = b.id
                        JOIN semester s ON b.id_semester = s.id
                        JOIN facility f ON cs.id_facility = f.id
                        JOIN department dp ON sb.id_department = dp.id
                        WHERE
                            (:#{#req.keyword} IS NULL 
                                OR sb.name LIKE CONCAT('%', :#{#req.keyword}, '%')
                                OR st.name LIKE CONCAT('%', :#{#req.keyword}, '%')
                                OR cs.class_subject_code LIKE CONCAT('%', :#{#req.keyword}, '%'))
                            AND (:#{#req.facilityName} IS NULL OR f.name = :#{#req.facilityName})
                            AND (:#{#req.subjectCode} IS NULL OR sb.Name = :#{#req.subjectCode})
                            AND (:#{#req.study} IS NULL OR cs.study = :#{#req.study})
                            AND (:#{#req.blockName} IS NULL OR b.Name = :#{#req.blockName})
                            AND (:#{#req.departmentName} IS NULL OR dp.Name = :#{#req.departmentName})
                    """,
            nativeQuery = true)
    Page<ClassSubjectResponse> searchClassSubjects(Pageable pageable, ClassSubjectRequest req);

    Optional<ClassSubject> findByClassSubjectCodeAndBlockAndFacilityAndSubject(
            String classSubjectCode,
            Block block,
            Facility facility,
            Subject subject);

    @Query(value = """
                SELECT
                        cs.id AS id,
                        cs.class_subject_code AS classSubjectCode,
                        sb.subject_code AS subjectCode,
                        CONCAT(sb.subject_code, ' - ', sb.name) AS subjectName,
                        cs.study AS shift,
                        cs.day AS day,
                        st.code AS staffCode,
                        st.name AS staffName,
                        b.id AS blockId,
                        CONCAT(b.name, ' - ', s.year, ' - ', s.name) AS blockName,
                        f.id AS facilityId,
                        f.name AS facilityName,
                        s.name AS semesterName,
                        s.year AS year
                    FROM class_subject cs
                    JOIN block b ON cs.id_block = b.id
                    JOIN semester s ON b.id_semester = s.id
                    JOIN facility f ON cs.id_facility = f.id
                    JOIN subject sb ON cs.id_subject = sb.id
                    JOIN staff st ON cs.id_staff = st.id
                WHERE cs.id = :#{#classSubjectId}
            """, nativeQuery = true)
    Optional<ClassSubjectResponse> getDetailClassSubject(@Param("classSubjectId") String classSubjectId);

    @Query("""
                SELECT cs
                FROM ClassSubject cs
                WHERE cs.block = :block
                  AND cs.facility = :facility
                  AND cs.staff = :staff
                  AND cs.day = :day
                  AND cs.study = :study
            """)
    Optional<ClassSubject> findDuplicateShift(@Param("block") Block block,
                                              @Param("facility") Facility facility,
                                              @Param("staff") Staff staff,
                                              @Param("day") Long day,
                                              @Param("study") study study);
}