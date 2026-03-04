package udpm.hn.server.core.admin.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.classSubject.model.request.BlockRequest;
import udpm.hn.server.core.admin.classSubject.model.response.BlockResponse;
import udpm.hn.server.entity.Block;
import udpm.hn.server.repository.BlockRepository;

import java.util.List;

@Repository
public interface BlockClassSubjectRepository extends BlockRepository {

    @Query(value = """
            SELECT
            	b.id AS 'blockId',
            	b.name AS 'blockName',
            	s.`year` AS 'year'
            FROM
            	block b
            LEFT JOIN semester s ON
            	b.id_semester = s.id
            WHERE
            	(:#{#request.year} IS NULL OR :#{#request.year} LIKE '' OR s.`year` = :#{#request.year}) AND 
            	(:#{#request.semesterId} IS NULL OR :#{#request.semesterId} LIKE '' OR s.id = :#{#request.semesterId})
            """, nativeQuery = true)
    List<BlockResponse> getAllBlockByYear(BlockRequest request);
    @Query(value = """
            SELECT
            	b.id AS 'blockId',
            	b.name AS 'blockName',
            	s.name AS 'semesterName',
            	s.`year` AS 'year'
            FROM
            	block b
            LEFT JOIN semester s ON
            	b.id_semester = s.id
            WHERE
            	(:#{#request.semesterId} IS NULL OR :#{#request.semesterId} LIKE '' OR s.id = :#{#request.semesterId}) and s.status = 0
            """, nativeQuery = true)
    List<BlockResponse> getAllBlock(BlockRequest request);
}
