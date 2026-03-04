package udpm.hn.server.core.manage.test.repository;

import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Student;
import udpm.hn.server.repository.StudentRepository;

import java.util.Optional;

@Repository
public interface TestStudentRepository extends StudentRepository {
    Optional<Student> findByCode(String studentCode);


}
