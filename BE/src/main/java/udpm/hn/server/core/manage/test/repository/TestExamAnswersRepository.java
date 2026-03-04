package udpm.hn.server.core.manage.test.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import udpm.hn.server.core.manage.test.model.response.ExamAnswerResponse;
import udpm.hn.server.repository.ExamAnswersRepository;

public interface TestExamAnswersRepository extends ExamAnswersRepository {
    @Query(value = """
            SELECT
               ea.id,
               ea.number_sentence  AS numberSentence,
               ea.correct_answer   AS correctAnswer
           FROM exam_answers ea
           JOIN exam_paper ep ON ea.id_exam = ep.id
           WHERE ep.id = :examId
           ORDER BY CAST(ea.number_sentence AS UNSIGNED) ASC
            """ , nativeQuery = true)
    Page<ExamAnswerResponse> findByExamAnswerAndExamPaperId(String examId, Pageable pageable);
}
