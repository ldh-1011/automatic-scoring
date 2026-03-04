package udpm.hn.server.infrastructure.job.exam.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.entity.ExamAnswers;
import udpm.hn.server.repository.ExamAnswersRepository;

import java.util.List;

public interface ConfigExamAnswersRepository extends ExamAnswersRepository {

    @Query(value = """
        SELECT DISTINCT number_sentence 
        FROM exam_answers
        WHERE id_exam = :examId
        ORDER BY number_sentence
        """, nativeQuery = true)
    List<Integer> findAllQuestionNumbers(@Param("examId") String examId);

    @Query("SELECT e FROM ExamAnswers e WHERE e.examPaper.id = :examPaperId")
    List<ExamAnswers> findAllByExamPaperId(@Param("examPaperId") String examPaperId);
}
