package udpm.hn.server.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;

import java.io.Serializable;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@DynamicUpdate
@Table(name = "exam_answers")
public class ExamAnswers extends PrimaryEntity implements Serializable {
    @Column(name = "number_sentence")
    private String numberSentence;

    @Column(name = "correct_answer")
    private String correctAnswer;

    @Column(name = "sentence_point")
    private Float sentencePoint;

    @ManyToOne
    @JoinColumn(name = "id_exam")
    private ExamPaper examPaper;
}
