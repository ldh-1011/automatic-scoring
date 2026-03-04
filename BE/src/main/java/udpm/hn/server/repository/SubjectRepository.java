package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import udpm.hn.server.entity.Subject;

public interface SubjectRepository extends JpaRepository<Subject, String> {
}
