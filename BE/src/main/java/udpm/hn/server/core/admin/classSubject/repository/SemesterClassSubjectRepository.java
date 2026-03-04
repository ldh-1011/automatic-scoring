package udpm.hn.server.core.admin.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.classSubject.model.request.SemesterRequest;
import udpm.hn.server.core.admin.classSubject.model.response.SemesterResponse;
import udpm.hn.server.repository.SemesterRepository;

import java.util.Optional;

@Repository
public interface SemesterClassSubjectRepository extends SemesterRepository {
    @Query(value = """
                SELECT
                    s.id AS semesterId,
                    s.name AS semesterName
                FROM
                    semester s
                WHERE
                    s.name = :#{#request.semesterName}
                    AND s.year = :#{#request.year}
            """, nativeQuery = true)
    Optional<SemesterResponse> findByNameAndYear(SemesterRequest request);

}
