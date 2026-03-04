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
@Table(name = "assignment_details")
public class AssignmentDetails extends PrimaryEntity implements Serializable {
    @Column(name = "number_sentence")
    private String sentenceNo;

    @Column(name = "student_answers")
    private String studentAnswers;

    @Column(name = "correct_answer")
    private String correctAnswer;


    @Column(name = "sentence point")
    private Float sentencePoint;

    @ManyToOne
    @JoinColumn(name = "id_assignment")
    private Assignment assignment;
}
