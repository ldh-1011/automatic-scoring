package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import udpm.hn.server.entity.ClassSubject;

import java.util.Optional;

public interface ClassSubjectRepository extends JpaRepository<ClassSubject, String> {
    Optional<ClassSubject> findByClassSubjectCode(String classSubjectCode);
}
