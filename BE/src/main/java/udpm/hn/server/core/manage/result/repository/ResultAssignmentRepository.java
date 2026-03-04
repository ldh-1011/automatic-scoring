package udpm.hn.server.core.manage.result.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.core.manage.result.model.response.ResultAssignmentResponse;
import udpm.hn.server.repository.AssignmentRepository;

public interface ResultAssignmentRepository extends AssignmentRepository {
  @Query(value = """
      SELECT DISTINCT
          a.id AS id,
          s.code AS studentCode,
          s.name AS studentName,
          e.exam_paper_code AS examCode,
          a.score AS score,
          a.status AS status
      FROM student s
               JOIN student_class_subject scs ON s.id = scs.id_student
               JOIN class_subject cs ON scs.id_class_subject = cs.id
               LEFT JOIN assignment a ON s.id = a.id_student
                                      AND a.id_class_subject = cs.id
                                      AND NOT (a.status = 1 AND a.file IS NULL)
               LEFT JOIN exam_paper e ON a.id_exam_paper = e.id
               LEFT JOIN exam_class_subject ecs ON e.id = ecs.id_exam
               LEFT JOIN staff st ON e.id_staff = st.id
      WHERE st.id = :staffId
        AND cs.class_subject_code = :classSubjectCode
        AND (:studentCode IS NULL OR :studentCode = '' OR s.code LIKE %:studentCode%)
        AND (:studentName IS NULL OR :studentName = '' OR s.name LIKE %:studentName%)
        AND (:status IS NULL OR a.status = :status)

      """, nativeQuery = true)
  Page<ResultAssignmentResponse> findResultsByStaffAndClassSubject(@Param("staffId") String staffId,
      @Param("classSubjectCode") String classSubjectCode,
      @Param("studentCode") String studentCode,
      @Param("studentName") String studentName,
      @Param("status") Integer status,
      Pageable pageable);
}
