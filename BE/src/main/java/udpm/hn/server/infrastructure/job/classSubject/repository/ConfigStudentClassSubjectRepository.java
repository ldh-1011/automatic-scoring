package udpm.hn.server.infrastructure.job.classSubject.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.infrastructure.constant.study;
import udpm.hn.server.repository.StudentClassSubjectRepository;

@Repository
public interface ConfigStudentClassSubjectRepository extends StudentClassSubjectRepository {
    @Query("SELECT CASE WHEN COUNT(scs) > 0 THEN true ELSE false END FROM StudentClassSubject scs WHERE scs.student.code = :studentId AND scs.classSubject.classSubjectCode = :classSubjectId")
    Boolean existsStudentInClassSubject(@Param("studentId") String studentId, @Param("classSubjectId") String classSubjectId);

    @Query("""
    SELECT CASE WHEN COUNT(scs) > 0 THEN true ELSE false END
    FROM StudentClassSubject scs
    WHERE scs.student.id = :studentId
      AND scs.classSubject.id = :classSubjectId
""")
    boolean existsStudentInSameClassSubject(
            @Param("studentId") String studentId,
            @Param("classSubjectId") String classSubjectId
    );


}
