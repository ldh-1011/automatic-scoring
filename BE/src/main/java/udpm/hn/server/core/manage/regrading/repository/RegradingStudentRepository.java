package udpm.hn.server.core.manage.regrading.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.manage.regrading.model.reponse.RegradingStudentReponse;
import udpm.hn.server.entity.ClassSubject;

@Repository
public interface RegradingStudentRepository extends JpaRepository<ClassSubject, String> {
    @Query(
            value = """
        SELECT
            cs.class_subject_code AS classSubjectCode,
            sub.name AS subjectName,
            f.name AS facilityName,
            cs.status AS status,
            cs.id AS classSubjectId,
            cs.study AS study,
            b.name AS blockName,
            CONCAT(b.name, ' - ', sm.name) AS blockSemesterName,
            COUNT(DISTINCT fb.id) AS feedbackCount
        FROM class_subject cs
            JOIN subject sub ON cs.id_subject = sub.id
            JOIN facility f ON cs.id_facility = f.id
            JOIN block b ON cs.id_block = b.id
            JOIN semester sm ON b.id_semester = sm.id
            JOIN assignment a ON a.id_class_subject = cs.id
            JOIN exam_paper ep ON a.id_exam_paper = ep.id
            JOIN staff s ON ep.id_staff = s.id
            JOIN student st ON a.id_student = st.id
            JOIN feedback fb ON fb.id_assignment = a.id
                            AND fb.id_student = st.id
                            AND fb.feedback_type IS NOT NULL
                            AND fb.feedback_status = 'PENDING'
        WHERE s.id = :staffId
          AND f.status = 0
          AND (:classSubjectCode IS NULL OR cs.class_subject_code LIKE %:classSubjectCode%)
          AND (:status IS NULL OR cs.status = :status)
          AND (:study IS NULL OR cs.study = :study)
          AND (:blockName IS NULL OR b.name LIKE %:blockName%)
        GROUP BY
            cs.class_subject_code,
            sub.name,
            f.name,
            cs.status,
            cs.id,
            cs.study,
            b.name,
            sm.name
        """,
            countQuery = """
        SELECT COUNT(DISTINCT cs.id)
        FROM class_subject cs
            JOIN assignment a ON a.id_class_subject = cs.id
            JOIN exam_paper ep ON a.id_exam_paper = ep.id
            JOIN staff s ON ep.id_staff = s.id
            JOIN feedback fb ON fb.id_assignment = a.id
                            AND fb.feedback_status = 'PENDING'
                            AND fb.feedback_type IS NOT NULL
        WHERE s.id = :staffId
          AND (:classSubjectCode IS NULL OR cs.class_subject_code LIKE %:classSubjectCode%)
          AND (:status IS NULL OR cs.status = :status)
          AND (:study IS NULL OR cs.study = :study)
          AND (:blockName IS NULL OR EXISTS (
              SELECT 1 FROM block b
              WHERE b.id = cs.id_block AND b.name LIKE %:blockName%
          ))
        """,
            nativeQuery = true
    )

    Page<RegradingStudentReponse> findByStaffIdAndFilters(
            @Param("staffId") String staffId,
            @Param("classSubjectCode") String classSubjectCode,
            @Param("status") Integer status,
            @Param("study") String study,
            @Param("blockName") String blockName,
            Pageable pageable
    );



}
