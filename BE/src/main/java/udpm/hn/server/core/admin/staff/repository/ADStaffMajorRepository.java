package udpm.hn.server.core.admin.staff.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.core.admin.staff.model.response.ADStaffByDepartmentFacility;
import udpm.hn.server.repository.MajorRepository;

import java.util.List;

public interface ADStaffMajorRepository extends MajorRepository {

    @Query(value = """
        select
            m.id as idMajor,
            m.name as nameMajor
        from
            major m
                left join major_facility mf ON m.id = mf.id_major
                left join department_facility df on mf.id_department_facility = df.id
                left join department d on df.id_department = d.id
        where d.id = :idDepartment and mf.status = 0 and df.status = 0 and d.status = 0 and m.status = 0
        """, nativeQuery = true)
    List<ADStaffByDepartmentFacility> getMajorByDepartment(@Param("idDepartment") String idDepartment);
}