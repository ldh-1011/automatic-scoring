package udpm.hn.server.core.admin.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.classSubject.model.response.SubjectResponse;
import udpm.hn.server.entity.Subject;
import udpm.hn.server.repository.SubjectRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectClassSubjectRepository extends SubjectRepository {
    Optional<Subject> findBySubjectCode(String subjectCode);

    @Query(value = """
            SELECT
                s.id as subjectId,
                s.subject_code as subjectCode,
                s.name as subjectName
            FROM
                subject s
            """, nativeQuery = true)
    List<SubjectResponse> getAllSubject();
}
