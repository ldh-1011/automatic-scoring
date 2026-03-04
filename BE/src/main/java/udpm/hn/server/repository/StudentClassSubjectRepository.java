package udpm.hn.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import udpm.hn.server.entity.ClassSubject;
import udpm.hn.server.entity.Student;
import udpm.hn.server.entity.StudentClassSubject;

public interface StudentClassSubjectRepository extends JpaRepository<StudentClassSubject, String> {
    boolean existsByStudentAndClassSubject(Student student, ClassSubject classSubject);


    boolean existsByStudentIdAndClassSubjectId(String studentId, String classSubjectId);
}
