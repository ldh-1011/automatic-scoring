package udpm.hn.server.infrastructure.job.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Block;
import udpm.hn.server.entity.Semester;
import udpm.hn.server.infrastructure.constant.BlockName;
import udpm.hn.server.repository.BlockRepository;

import java.util.List;

@Repository
public interface BlockExcelCustomRepository extends BlockRepository {

    @Query(value = """
            SELECT CONCAT(b.name, ' - ', s.name, ' - ', s.year) AS blockName
            FROM block b 
            JOIN semester s ON b.id_semester = s.id
            WHERE s.id = :semesterId
            AND b.status = 0
            """, nativeQuery = true)
    List<String> findAllBySemester(String semesterId);

    List<Block> findAllByNameAndSemester(BlockName blockName, Semester semester);

}
