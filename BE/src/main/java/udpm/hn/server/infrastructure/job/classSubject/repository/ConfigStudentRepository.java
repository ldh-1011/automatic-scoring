package udpm.hn.server.infrastructure.job.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.*;
import udpm.hn.server.repository.StudentRepository;

import java.util.Optional;

@Repository
public interface ConfigStudentRepository extends StudentRepository {

    @Query("SELECT s FROM Student s WHERE s.code = :studentCode")
    Optional<Student> findStudentByCode(@Param("studentCode") String studentCode);
}
