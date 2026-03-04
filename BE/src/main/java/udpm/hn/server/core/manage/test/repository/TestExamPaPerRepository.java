package udpm.hn.server.core.manage.test.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.manage.test.model.response.ExamPaperDetailResponse;
import udpm.hn.server.core.manage.test.model.response.TestExamPaperResponse;
import udpm.hn.server.entity.ExamPaper;
import udpm.hn.server.repository.ExamPaperRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TestExamPaPerRepository extends ExamPaperRepository {

    @Query(value = """
            SELECT
                ep.id AS id,
                ep.exam_paper_code AS examPaperCode,
                ep.path AS path,
                ep.status AS status,
                cs.class_subject_code AS classSubjectCode
            FROM exam_paper ep
                     LEFT JOIN assignment a ON ep.id = a.id_exam_paper
                     LEFT JOIN student s ON a.id_student = s.id
                     LEFT JOIN staff st ON ep.id_staff = st.id
                     LEFT JOIN exam_class_subject esc ON ep.id = esc.id_exam
                     LEFT JOIN class_subject cs ON cs.id = esc.id_class_subject
            WHERE st.id = :staffId
              AND cs.id = :classSubjectId
              AND (:examPaperCode IS NULL OR :examPaperCode = '' OR ep.exam_paper_code LIKE %:examPaperCode%)
            """,
            nativeQuery = true)
    Page<TestExamPaperResponse> findByExamPaperStaffIdAndClassSubject(
            @Param("staffId") String staffId,
            @Param("classSubjectId") String classSubjectId,
            @Param("examPaperCode") String examPaperCode,
            Pageable pageable
    );


    Optional<ExamPaper> findByExamPaperType(String examPaperCode);

    @Query(value = """
            SELECT ep.id AS id,
                   ep.exam_paper_code AS examPaperCode,
                   ep.path AS path,
                   ep.status AS status,
                   cs.class_subject_code AS classSubjectCode,
                   CONCAT(s.code, ' - ', s.name, ' - ', s.email) AS studentInfo
            FROM exam_paper ep
                     LEFT JOIN assignment a ON ep.id = a.id_exam_paper
                     LEFT JOIN student s ON a.id_student = s.id
                     LEFT JOIN staff st ON ep.id_staff = st.id
                     LEFT JOIN exam_class_subject esc ON ep.id = esc.id_exam
                     LEFT JOIN class_subject cs ON cs.id = esc.id_class_subject
            WHERE st.id = :staffId
              AND cs.id = :classSubjectId
              AND ep.id = :examId
            """, nativeQuery = true)
    List<ExamPaperDetailResponse> findExamDetail(
            @Param("staffId") String staffId,
            @Param("classSubjectId") String classSubjectId,
            @Param("examId") String examId
    );
}
