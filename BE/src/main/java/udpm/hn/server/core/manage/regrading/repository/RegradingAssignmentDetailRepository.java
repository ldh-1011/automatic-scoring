package udpm.hn.server.core.manage.regrading.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.core.manage.regrading.model.reponse.RegradingAssignmentDetailResponse;
import udpm.hn.server.core.manage.result.model.response.ResultAssignmentDetailResponse;
import udpm.hn.server.repository.AssignmentDetailsRepository;

public interface RegradingAssignmentDetailRepository extends AssignmentDetailsRepository {

    @Query(value = """
            SELECT 
                ad.number_sentence AS numberSentence,
                ad.student_answers AS studentAnswers,
                ad.correct_answer AS correctAnswer
            FROM assignment_details ad
                     JOIN assignment a ON ad.id_assignment = a.id
                     JOIN exam_paper ep ON a.id_exam_paper = ep.id
            WHERE a.id = :assignmentId
            ORDER BY CAST(ad.number_sentence AS UNSIGNED)
            """, nativeQuery = true)
    Page<RegradingAssignmentDetailResponse> findByAssignmentId(
            @Param("assignmentId") String assignmentId,
            Pageable pageable
    );


}
