package udpm.hn.server.infrastructure.job.test.repository;

import udpm.hn.server.entity.ExamAnswers;
import udpm.hn.server.repository.ExamAnswersRepository;

public interface ExcelExamAnswersRepository extends ExamAnswersRepository {
    void deleteByExamPaper_Id(String examId);
}
