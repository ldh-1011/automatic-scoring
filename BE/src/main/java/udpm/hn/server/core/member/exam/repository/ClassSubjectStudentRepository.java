package udpm.hn.server.core.member.exam.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.member.exam.model.response.StudentClassSubjectResponse;
import udpm.hn.server.repository.StudentClassSubjectRepository;

@Repository
public interface ClassSubjectStudentRepository extends StudentClassSubjectRepository {

       @Query(value = """

                      SELECT
                         s.name AS name,
                         sub.subject_code AS subjectCode,
                         cs.class_subject_code AS classSubjectCode,
                         CAST(cs.id AS CHAR) AS classSubjectId,
                         b.name AS blockName,
                         ep.exam_paper_code AS examPaperCode,
                         ep.path AS examFileUrl,
                         a.created_date AS assignmentDate,
                         a.submitted_at AS submissionDate,
                         a.score AS score,
                         a.id,
                         CAST(ep.id AS CHAR) AS examId
                     FROM student_class_subject scs
                     JOIN student s ON scs.id_student = s.id
                     JOIN class_subject cs ON scs.id_class_subject = cs.id
                     JOIN subject sub ON cs.id_subject = sub.id
                     JOIN block b ON cs.id_block = b.id
                     LEFT JOIN assignment a
                            ON a.id_student = scs.id_student
                            AND a.id_class_subject = cs.id
                     LEFT JOIN exam_paper ep
                            ON ep.id = a.id_exam_paper
                     WHERE scs.id_student = :studentId AND cs.status = 0
                       AND (:examPaperCode IS NULL OR ep.exam_paper_code LIKE CONCAT('%', :examPaperCode, '%'))
                       AND (:subjectCode IS NULL OR sub.subject_code LIKE CONCAT('%', :subjectCode, '%'))
                       AND (:classSubjectCode IS NULL OR cs.class_subject_code LIKE CONCAT('%', :classSubjectCode, '%'))
                       AND (:blockName IS NULL OR b.name LIKE CONCAT('%', :blockName, '%'))
                       AND (
                           :status IS NULL OR :status = '' OR
                           (:status = 'submitted' AND a.submitted_at IS NOT NULL) OR
                           (:status = 'not_submitted' AND a.submitted_at IS NULL)
                       )
                     """, nativeQuery = true)
       Page<StudentClassSubjectResponse> findClassInfoByStudentIdAndExamPaper(
                     @Param("studentId") String studentId,
                     @Param("examPaperCode") String examPaperCode,
                     @Param("subjectCode") String subjectCode,
                     @Param("classSubjectCode") String classSubjectCode,
                     @Param("blockName") String blockName,
                     @Param("status") String status,
                     Pageable pageable);

       @Query(value = """

                      SELECT
                         s.name AS name,
                         sub.subject_code AS subjectCode,
                         cs.class_subject_code AS classSubjectCode,
                         CAST(cs.id AS CHAR) AS classSubjectId,
                         b.name AS blockName,
                         ep.exam_paper_code AS examPaperCode,
                         ep.path AS examFileUrl,
                         a.created_date AS assignmentDate,
                         a.submitted_at AS submissionDate,
                         a.score AS score,
                         a.id,
                         CAST(ep.id AS CHAR) AS examId
                     FROM student_class_subject scs
                     JOIN student s ON scs.id_student = s.id
                     JOIN class_subject cs ON scs.id_class_subject = cs.id
                     JOIN subject sub ON cs.id_subject = sub.id
                     JOIN block b ON cs.id_block = b.id
                     LEFT JOIN assignment a
                            ON a.id_student = scs.id_student
                            AND a.id_class_subject = cs.id
                     LEFT JOIN exam_paper ep
                            ON ep.id = a.id_exam_paper
                     WHERE scs.id_student = :studentId AND cs.status = 0 AND cs.id = :classSubjectId
                     """, nativeQuery = true)
       Page<StudentClassSubjectResponse> findAssignmentsByStudentAndClass(
                     @Param("studentId") String studentId,
                     @Param("classSubjectId") String classSubjectId,
                     Pageable pageable);
}
