package udpm.hn.server.infrastructure.job.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Department;
import udpm.hn.server.repository.DepartmentRepository;

import java.util.List;

@Repository
public interface ConfigDepartmentRepository extends DepartmentRepository {
    @Query("SELECT s.name FROM Staff s WHERE s.code = :code AND s.status = 0")
    List<Department> findNameByCode(@Param("code") String code);

    @Query(value = "SELECT code FROM department WHERE status = 0 ", nativeQuery = true)
    List<String> findAllCodes();
}
