package udpm.hn.server.core.manage.regrading.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import udpm.hn.server.core.manage.regrading.model.reponse.RegradingFeedbackReponse;
import udpm.hn.server.repository.FeedbackRepository;

public interface RegradingFeedbackRepository extends  FeedbackRepository {
    @Query(value = """
               SELECT DISTINCT
                                                                             a.id AS id,
                                                                             s.code AS studentCode,
                                                                             s.name AS studentName,
                                                                             e.exam_paper_code AS examCode,
                                                                             a.score AS score,
                                                                             fb.feedback_type as feedbackType,
                                                                             fb.feedback_status as feedbackStatus,
                                                                             fb.reason as reason,
                                                                             fb.id as feedbackId,
                                                                             fb.new_score as newScore,
                                                                             fb.status as status
                                                                         FROM student s
                                                                                  JOIN student_class_subject scs ON s.id = scs.id_student
                                                                                  JOIN class_subject cs ON scs.id_class_subject = cs.id
                                                                                  LEFT JOIN assignment a ON s.id = a.id_student AND a.id_class_subject = cs.id
                                                                                  LEFT JOIN exam_paper e ON a.id_exam_paper = e.id
                                                                                  LEFT JOIN exam_class_subject ecs ON e.id = ecs.id_exam
                                                                                  LEFT JOIN staff st ON e.id_staff = st.id
                                                                                  join feedback fb on fb.id_assignment=a.id and fb.id_staff=st.id and s.id=fb.id_student
            WHERE st.id = :staffId
              AND cs.class_subject_code = :classSubjectCode
              AND (:studentCode IS NULL OR :studentCode = '' OR s.code LIKE %:studentCode%)
              AND (:studentName IS NULL OR :studentName = '' OR s.name LIKE %:studentName%)
              AND (:status IS NULL OR a.status = :status ) AND fb.feedback_status= 'PENDING'
             
            """,
            nativeQuery = true)
    Page<RegradingFeedbackReponse> findRegradingsByStaffAndClassSubject(@Param("staffId") String staffId,
                                                                        @Param("classSubjectCode") String classSubjectCode,
                                                                        @Param("studentCode") String studentCode,
                                                                        @Param("studentName") String studentName,
                                                                        @Param("status") Integer status,
                                                                        Pageable pageable);

}
