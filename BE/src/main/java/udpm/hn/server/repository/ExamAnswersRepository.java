package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import udpm.hn.server.entity.ExamAnswers;

public interface ExamAnswersRepository extends JpaRepository<ExamAnswers, String> {
}