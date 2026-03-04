package udpm.hn.server.core.admin.facility.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.facility.model.repository.FacilityRequest;
import udpm.hn.server.core.admin.facility.model.request.DetailFacilityResponse;
import udpm.hn.server.core.admin.facility.model.request.FacilityResponse;
import udpm.hn.server.entity.Facility;
import udpm.hn.server.repository.FacilityRepository;

import java.util.List;

@Repository
public interface FacilityExtendRepository extends FacilityRepository {

    @Query(
            value = """
        SELECT
            ROW_NUMBER() OVER (ORDER BY fa.created_date DESC) AS orderNumber,
            fa.created_date AS createdDate,
            fa.id AS id,
            fa.name AS facilityName,
            fa.code AS facilityCode,
            fa.status AS facilityStatus
        FROM facility fa
        WHERE
            (:#{#request.name} IS NULL OR fa.name LIKE CONCAT('%',:#{#request.name},'%') OR fa.code LIKE CONCAT('%',:#{#request.name},'%'))
            AND (:#{#request.status} IS NULL OR fa.status = :#{#request.status})
        ORDER BY fa.created_date DESC
        """,
            countQuery = """
        SELECT COUNT(DISTINCT fa.id)
        FROM facility fa
        WHERE
            (:#{#request.name} IS NULL OR fa.name LIKE CONCAT('%',:#{#request.name},'%'))
            AND (:#{#request.status} IS NULL OR fa.status = :#{#request.status})
        """,
            nativeQuery = true
    )
    Page<FacilityResponse> getAllFacility(Pageable pageable, FacilityRequest request);


    List<Facility> findAllByName(String name);

    boolean existsByNameAndIdNot(String name, String id);
    @Query(value = """
        SELECT
            f.id AS id,
            f.code AS facilityCode,
            f.name AS facilityName
        FROM
            Facility f
        WHERE
            f.id = :id
        """, countQuery = """
        SELECT
            COUNT(f.id)
        FROM
            Facility f
        WHERE
            f.id = :id
        """)
    DetailFacilityResponse getDetailFacility(String id);

}
