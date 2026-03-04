package udpm.hn.server.infrastructure.job.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Subject;
import udpm.hn.server.repository.SubjectRepository;

import java.util.List;

@Repository
public interface SubjectExcelCustomRepository extends SubjectRepository {

    List<Subject> findAllBySubjectCode(String subjectCode);

    @Query(value = """
                  SELECT CONCAT(s.subject_code,' - ', s.name)
                  FROM subject s WHERE s.status = 0
            """, nativeQuery = true)
    List<String> findAllSubject();

}
