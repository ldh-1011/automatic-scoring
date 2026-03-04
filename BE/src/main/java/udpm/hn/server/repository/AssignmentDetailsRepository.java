package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import udpm.hn.server.entity.AssignmentDetails;

public interface AssignmentDetailsRepository extends JpaRepository<AssignmentDetails, String> {
}