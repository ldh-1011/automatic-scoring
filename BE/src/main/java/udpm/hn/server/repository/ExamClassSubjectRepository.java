package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.ExamClassSubject;

import java.util.Optional;

@Repository
public interface ExamClassSubjectRepository extends JpaRepository<ExamClassSubject, String> {
    Optional<ExamClassSubject> findByExamPaperId(String examPaperId);
}
