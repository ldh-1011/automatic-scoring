package udpm.hn.server.infrastructure.job.exam.repository;

import udpm.hn.server.repository.AssignmentDetailsRepository;

public interface ConfigAssignmentDetailsRepository extends AssignmentDetailsRepository {
    void deleteAllByAssignmentId(String assignmentId);
}
