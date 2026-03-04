package udpm.hn.server.core.admin.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import udpm.hn.server.core.admin.classSubject.model.response.DepartmentResponse;
import udpm.hn.server.repository.DepartmentRepository;

import java.util.List;

@Repository
public interface DepartmentClassSubjectRepository extends DepartmentRepository {
    @Query(
            value = """
                    SELECT
                        d.id as departmentId,
                        d.name as departmentName,
                        d.code as departmentCode
                    FROM
                        department d
                    """,
            nativeQuery = true
    )
    List<DepartmentResponse> getAllDepartment();
}
