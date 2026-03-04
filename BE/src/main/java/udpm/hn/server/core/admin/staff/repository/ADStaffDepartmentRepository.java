package udpm.hn.server.core.admin.staff.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.core.admin.staff.model.response.ADStaffByDepartmentFacility;
import udpm.hn.server.repository.DepartmentRepository;

import java.util.List;

public interface ADStaffDepartmentRepository extends DepartmentRepository {

    @Query(value =
            """
              select DISTINCT
                  d.id   as idDepartment,
                     d.name as nameDepartment
              from department d
                       left join department_facility df on d.id = df.id_department
                       left join facility f on df.id_facility = f.id
                       left join major_facility mf ON df.id = mf.id_department_facility
                       left join major m ON d.id = m.id_deparment
              where f.id = :idFacility
                and m.status =0
            """ , nativeQuery = true)
    List<ADStaffByDepartmentFacility> getAllDepartmentByFacility(@Param("idFacility")String  idFacility);

}