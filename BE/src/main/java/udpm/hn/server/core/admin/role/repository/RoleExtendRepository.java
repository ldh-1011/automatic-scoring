package udpm.hn.server.core.admin.role.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.role.model.repository.RoleRequest;
import udpm.hn.server.core.admin.role.model.request.RoleResponse;
import udpm.hn.server.repository.RoleRepository;


@Repository
public interface RoleExtendRepository extends RoleRepository {

    @Query(
            value = """
                    SELECT
                        ROW_NUMBER() OVER (ORDER BY rl.id DESC) AS orderNumber,
                        rl.id AS id,
                        rl.name AS roleName,
                        rl.code AS roleCode,
                        fa.name AS facilityName,
                        rl.created_date AS createdDate
                    FROM
                        role rl
                    LEFT JOIN 
                        facility fa ON rl.id_facility = fa.id
                    WHERE
                        (:#{#request.name} IS NULL 
                            OR rl.name LIKE CONCAT('%',:#{#request.name},'%') 
                            OR rl.code LIKE CONCAT('%',:#{#request.name},'%')
                        )
                        AND (:#{#request.facilityName} IS NULL 
                            OR fa.name LIKE CONCAT('%',:#{#request.facilityName},'%')
                        )
                    """,

            countQuery = """
                    SELECT
                        COUNT(DISTINCT rl.id)
                    FROM
                        role rl
                    LEFT JOIN 
                        facility fa ON rl.id_facility = fa.id
                    WHERE
                        (:#{#request.name} IS NULL 
                            OR rl.name LIKE CONCAT('%',:#{#request.name},'%') 
                            OR rl.code LIKE CONCAT('%',:#{#request.name},'%')
                        )
                        AND (:#{#request.facilityName} IS NULL 
                            OR fa.name LIKE CONCAT('%',:#{#request.facilityName},'%')
                        )
                    """,
            nativeQuery = true
    )
    Page<RoleResponse> getAllRole(Pageable pageable, RoleRequest request);
}
