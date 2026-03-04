package udpm.hn.server.infrastructure.job.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Facility;
import udpm.hn.server.repository.FacilityRepository;

import java.util.List;

@Repository
public interface ConfigFacilityRepository extends FacilityRepository {
    List<Facility> findAllByName(String facilityName);

    @Query(value = """
            SELECT DISTINCT fc.name 
            FROM facility fc
            WHERE fc.status = 0
            """, nativeQuery = true)
    List<String> findAllDistinct();

    @Query(value = """
               SELECT DISTINCT fc.name\s
                        FROM facility fc
                        WHERE fc.status = 0 AND fc.id LIKE 'H'
            """, nativeQuery = true)
    List<String> findAllDistinctByIdFacility(@Param("idFacility") String idFacility);

}
