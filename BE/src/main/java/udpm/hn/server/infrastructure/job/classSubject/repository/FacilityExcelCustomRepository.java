package udpm.hn.server.infrastructure.job.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Facility;
import udpm.hn.server.repository.FacilityRepository;

import java.util.List;

@Repository
public interface FacilityExcelCustomRepository extends FacilityRepository {

    @Query(value = """
                  SELECT name FROM facility WHERE status = 0 ORDER BY name ASC
            """, nativeQuery = true)
    List<String> findAllFacilityNames();

    List<Facility> findAllByName(String facilityName);

}
