package udpm.hn.server.infrastructure.job.classSubject.repository;

import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Semester;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.infrastructure.constant.SemesterName;
import udpm.hn.server.repository.SemesterRepository;

import java.util.List;

@Repository
public interface SemesterExcelCustomRepository extends SemesterRepository {

    List<Semester> findAllBySemesterNameAndYearAndStatus(SemesterName semesterName, Integer year, EntityStatus status);

}
