package udpm.hn.server.infrastructure.job.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Block;
import udpm.hn.server.entity.Semester;
import udpm.hn.server.infrastructure.constant.BlockName;
import udpm.hn.server.repository.BlockRepository;

import java.util.List;

@Repository
public interface ConfigBlockRepository extends BlockRepository {
    @Query(value = """
            SELECT CONCAT(b.name, ' - ' , s.name , ' - ', s.year ) AS blockName
            FROM block b
            JOIN semester s ON b.id_semester = s.id
            WHERE s.id = :semesterId
            AND b.status = 0
            """, nativeQuery = true)
    List<String> findAllBySemester(String semesterId);


    List<Block> findAllByNameAndSemester(BlockName blockName, Semester semester);

    @Query(value = """
            SELECT b.*
            FROM block b
            JOIN semester s ON b.id_semester = s.id
            WHERE CONCAT(b.name, ' - ', s.name, ' - ', s.year) = :blockName
            AND b.status = 0
            LIMIT 1
            """, nativeQuery = true)
    Block findByBlockName(@Param("blockName") String blockName);

    @Query("""
                SELECT b FROM Block b
                WHERE b.name = :blockName
                AND b.semester.id = :semesterId
                AND b.status = 0
            """)
    List<Block> findByNameAndSemesterId(@Param("blockName") BlockName blockName, @Param("semesterId") Long semesterId);

    @Query("""
                SELECT b FROM Block b 
                WHERE b.name = :blockName 
                AND b.semester.semesterName = :semesterName 
                AND b.semester.year = :year 
                AND b.status = 0
            """)
    List<Block> findByNameAndSemesterNameAndYear(
            @Param("blockName") String blockName,
            @Param("semesterName") String semesterName,
            @Param("year") int year
    );
}
