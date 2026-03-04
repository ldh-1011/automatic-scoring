package udpm.hn.server.infrastructure.job.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Block;
import udpm.hn.server.entity.ClassSubject;
import udpm.hn.server.entity.Facility;
import udpm.hn.server.entity.Subject;

import udpm.hn.server.infrastructure.job.classSubject.model.ClassSubjectSearchParams;
import udpm.hn.server.repository.ClassSubjectRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassSubjectExcelCustomRepository extends ClassSubjectRepository {

    @Query(value = """
                  SELECT cs.id,
                         cs.id_block,
                         cs.id_facility,
                         cs.id_subject,
                         cs.id_staff,
                         cs.day,
                         cs.shift,
                         cs.class_subject_code,
                         cs.status,
                         cs.created_date,
                         cs.last_modified_date
                  FROM class_subject cs
                  WHERE cs.id_block = :#{#params.idBlock}
                  AND cs.id_facility = :#{#params.idFacility}
                  AND cs.id_subject = :#{#params.idSubject}
                  AND cs.id_staff = :#{#params.idStaff}
                  AND cs.day = :#{#params.day}
                  AND cs.class_subject_code = :#{#params.classCode}
                  AND cs.status = 0
            """, nativeQuery = true)
    List<ClassSubject> findByParams(@Param("params") ClassSubjectSearchParams params);

    Optional<ClassSubject> findByClassSubjectCodeAndBlockAndFacilityAndSubject(String classSubjectCode,
                                                                               Block block,
                                                                               Facility facility,
                                                                               Subject subject);

}
