package udpm.hn.server.core.member.exam.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.core.member.exam.model.response.AssignmentDetailResponse;
import udpm.hn.server.repository.AssignmentDetailsRepository;

import java.util.List;

public interface ExamAssignmentDetailRepository extends AssignmentDetailsRepository {
    @Query(value = """
            SELECT number_sentence AS numberSentence, student_answers AS studentAnswers , correct_answer AS correctAnswer
            FROM assignment_details ad
                     JOIN assignment a ON ad.id_assignment = a.id
                     JOIN exam_paper ep ON a.id_exam_paper = ep.id
            WHERE ep.id = :examId
            ORDER BY CAST(ad.number_sentence AS UNSIGNED)
            """, nativeQuery = true)
    List<AssignmentDetailResponse> findByExamId(@Param("examId") String examId);
}
