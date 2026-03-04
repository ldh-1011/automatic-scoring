package udpm.hn.server.infrastructure.job.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Subject;
import udpm.hn.server.repository.SubjectRepository;

import java.util.List;

@Repository
public interface ConfigSubjectRepository extends SubjectRepository {
    List<Subject> findAllBySubjectCode(String subjectCode);

    @Query(value = """
            SELECT s.subject_code
            FROM subject s WHERE s.status = 0
            """, nativeQuery = true)
    List<String> findAllSubject();

    @Query(value = """
            SELECT *
            FROM subject s
            WHERE CONCAT(s.subject_code, ' - ', s.name) = :subjectFullName
            AND s.status = 0
            LIMIT 1
            """, nativeQuery = true)
    Subject findBySubjectFullName(@Param("subjectFullName") String subjectFullName);
}
