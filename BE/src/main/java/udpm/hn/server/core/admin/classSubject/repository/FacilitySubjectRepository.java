package udpm.hn.server.core.admin.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.repository.FacilityRepository;

import java.util.List;

@Repository
public interface FacilitySubjectRepository extends FacilityRepository {
    @Query(value = """
            SELECT * FROM facility
            """, nativeQuery = true)
    List<String> findAllFacilityNames();
}
