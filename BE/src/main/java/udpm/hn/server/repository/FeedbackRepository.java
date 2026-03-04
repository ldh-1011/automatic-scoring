package udpm.hn.server.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import udpm.hn.server.entity.Feedback;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, String> {

    @Query("SELECT f FROM Feedback f " +
           "JOIN FETCH f.assignment a " +
           "JOIN FETCH f.student s " +
           "WHERE f.student.id = :studentId " +
           "ORDER BY f.submittedAt DESC")
    Page<Feedback> findByStudentIdOrderBySubmittedAtDesc(@Param("studentId") String studentId, Pageable pageable);

    @Query("SELECT f FROM Feedback f " +
           "JOIN FETCH f.assignment a " +
           "JOIN FETCH a.examPaper ep " +
           "JOIN FETCH a.classSubject cs " +
           "JOIN FETCH f.student s " +
           "WHERE f.student.id = :studentId " +
           "AND a.id = :assignmentId")
    Optional<Feedback> findByStudentIdAndAssignmentId(@Param("studentId") String studentId, @Param("assignmentId") String assignmentId);

    @Query("SELECT f FROM Feedback f " +
           "JOIN FETCH f.assignment a " +
           "JOIN FETCH a.examPaper ep " +
           "JOIN FETCH a.classSubject cs " +
           "JOIN FETCH f.student s " +
           "WHERE f.student.id = :studentId " +
           "AND a.submittedAt IS NOT NULL " +
           "AND a.score IS NOT NULL " +
           "ORDER BY a.submittedAt DESC")
    List<Feedback> findSubmittedAssignmentsWithFeedback(@Param("studentId") String studentId);

    boolean existsByStudentIdAndAssignmentId(String studentId, String assignmentId);
}
