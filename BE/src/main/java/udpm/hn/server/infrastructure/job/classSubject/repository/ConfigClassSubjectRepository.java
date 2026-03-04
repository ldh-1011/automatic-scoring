package udpm.hn.server.infrastructure.job.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Block;
import udpm.hn.server.entity.ClassSubject;
import udpm.hn.server.entity.Facility;
import udpm.hn.server.entity.Subject;
import udpm.hn.server.repository.ClassSubjectRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConfigClassSubjectRepository extends ClassSubjectRepository {

    @Query("SELECT c FROM ClassSubject c WHERE c.classSubjectCode = :code AND c.block = :block AND c.facility = :facility AND c.subject = :subject")
    Optional<ClassSubject> findByFields(
            @Param("code") String code,
            @Param("block") Block block,
            @Param("facility") Facility facility,
            @Param("subject") Subject subject
    );

    List<ClassSubject> findAllByClassSubjectCodeAndBlockAndFacilityAndSubject(
            String classSubjectCode,
            Block block,
            Facility facility,
            Subject subject
    );

}
