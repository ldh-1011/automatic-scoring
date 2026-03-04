package udpm.hn.server.core.admin.classSubject.repository;

import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Student;
import udpm.hn.server.repository.StudentRepository;

import java.util.Optional;

@Repository
public interface StudentClassExtenRepository extends StudentRepository {
    Optional<Student> findByCode(String codes);
}
