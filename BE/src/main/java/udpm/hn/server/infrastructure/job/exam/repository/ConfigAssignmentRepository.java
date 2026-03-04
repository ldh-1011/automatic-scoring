package udpm.hn.server.infrastructure.job.exam.repository;

import udpm.hn.server.entity.Assignment;
import udpm.hn.server.repository.AssignmentRepository;

import java.util.Optional;

public interface ConfigAssignmentRepository extends AssignmentRepository {
    Optional<Assignment> findByStudentIdAndExamPaperIdAndClassSubjectId(
            String studentId,
            String examPaperId,
            String classSubjectId
    );
}
