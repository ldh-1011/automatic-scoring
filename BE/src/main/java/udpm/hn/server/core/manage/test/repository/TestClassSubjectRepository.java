package udpm.hn.server.core.manage.test.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.manage.result.model.response.ResultClassSubjectResponse;
import udpm.hn.server.core.manage.test.model.response.TestClassSubjectResponse;
import udpm.hn.server.entity.ClassSubject;
import udpm.hn.server.repository.ClassSubjectRepository;

@Repository
public interface TestClassSubjectRepository extends ClassSubjectRepository {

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
                        COUNT(scs.id) AS studentCount
                    FROM class_subject cs
                             JOIN subject sub ON cs.id_subject = sub.id
                             JOIN facility f ON cs.id_facility = f.id
                             JOIN staff s ON cs.id_staff = s.id
                             JOIN block b ON cs.id_block = b.id
                             JOIN semester sm ON b.id_semester = sm.id
                             LEFT JOIN student_class_subject scs ON cs.id = scs.id_class_subject
                             LEFT JOIN student st ON scs.id_student = st.id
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
                    SELECT COUNT(*)
                    FROM class_subject cs
                             JOIN subject sub ON cs.id_subject = sub.id
                             JOIN facility f ON cs.id_facility = f.id
                             JOIN staff s ON cs.id_staff = s.id
                             JOIN block b ON cs.id_block = b.id
                             JOIN semester sm ON b.id_semester = sm.id
                    WHERE s.id = :staffId
                      AND f.status = 0
                      AND (:classSubjectCode IS NULL OR cs.class_subject_code LIKE %:classSubjectCode%)
                      AND (:status IS NULL OR cs.status = :status)
                      AND (:study IS NULL OR cs.study = :study)
                      AND (:blockName IS NULL OR b.name LIKE %:blockName%)
                    """,
            nativeQuery = true
    )
    Page<TestClassSubjectResponse> findByStaffIdAndFilters(
            @Param("staffId") String staffId,
            @Param("classSubjectCode") String classSubjectCode,
            @Param("status") Integer status,
            @Param("study") String study,
            @Param("blockName") String blockName,
            Pageable pageable
    );
}
