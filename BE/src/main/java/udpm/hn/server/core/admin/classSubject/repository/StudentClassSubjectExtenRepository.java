package udpm.hn.server.core.admin.classSubject.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.entity.Block;
import udpm.hn.server.entity.Student;
import udpm.hn.server.entity.StudentClassSubject;
import udpm.hn.server.infrastructure.constant.study;
import udpm.hn.server.repository.StudentClassSubjectRepository;
import udpm.hn.server.repository.SubjectRepository;

import java.util.List;

public interface StudentClassSubjectExtenRepository extends StudentClassSubjectRepository {
    @Query("SELECT CASE WHEN COUNT(scs) > 0 THEN true ELSE false END FROM StudentClassSubject scs WHERE scs.student.id = :studentId AND scs.classSubject.id = :classSubjectId")
    Boolean existsStudentInClassSubject(@Param("studentId") String studentId,
                                        @Param("classSubjectId") String classSubjectId);

    List<StudentClassSubject> findAllByClassSubject_Id(String classSubjectId);

    @Query("SELECT scs.student FROM StudentClassSubject scs WHERE scs.classSubject.id = :classSubjectId")
    List<Student> findStudentsByClassSubjectId(@Param("classSubjectId") String classSubjectId);

    @Modifying
    @Query("DELETE FROM StudentClassSubject s WHERE s.classSubject.id = :id")
    void deleteByClassSubjectId(@Param("id") String classSubjectId);

    @Query("SELECT CASE WHEN COUNT(scs) > 0 THEN TRUE ELSE FALSE END " +
            "FROM StudentClassSubject scs " +
            "WHERE scs.student.id = :studentId " +
            "AND scs.classSubject.block = :block " +
            "AND scs.classSubject.day = :day " +
            "AND scs.classSubject.study = :study " +
            "AND scs.status = 0")
    boolean existsStudentDuplicateShift(@Param("studentId") String studentId,
                                        @Param("block") Block block,
                                        @Param("day")Long day,
                                        @Param("study") study study);

    List<StudentClassSubject> findByClassSubject_Id(String classSubjectId);
}
