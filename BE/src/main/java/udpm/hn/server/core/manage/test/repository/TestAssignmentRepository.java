package udpm.hn.server.core.manage.test.repository;

import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Assignment;
import udpm.hn.server.entity.ClassSubject;
import udpm.hn.server.entity.ExamPaper;
import udpm.hn.server.entity.Student;
import udpm.hn.server.repository.AssignmentRepository;

import java.util.List;

@Repository
public interface TestAssignmentRepository extends AssignmentRepository {
    boolean existsByExamPaperAndClassSubjectAndStudent(
            ExamPaper examPaper,
            ClassSubject classSubject,
            Student student
    );

    boolean existsByClassSubjectAndStudent(ClassSubject classSubject, Student student);

    List<Assignment> findByExamPaperAndClassSubject(ExamPaper examPaper, ClassSubject classSubject);

    boolean existsByClassSubjectAndStudentAndExamPaperNot(ClassSubject classSubject, Student student, ExamPaper examPaper);

}
