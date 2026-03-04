package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import udpm.hn.server.entity.Assignment;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, String> {
    List<Assignment> findByStudentIdAndSubmittedAtIsNotNullAndScoreIsNotNull(String studentId);

    List<Assignment> findByClassSubject_Id(String classSubjectId);
}
