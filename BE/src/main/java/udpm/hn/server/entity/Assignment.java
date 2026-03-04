package udpm.hn.server.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicUpdate;
import udpm.hn.server.entity.base.PrimaryEntity;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@DynamicUpdate
@Table(name = "assignment")
public class Assignment extends PrimaryEntity implements Serializable {

    @Column(name = "file")
    private String fileUrl;

    @Column(name = "score")
    private Float score;

    private LocalDateTime submittedAt;

    @ManyToOne
    @JoinColumn(name = "id_student")
    private Student student;

    @ManyToOne
    @JoinColumn(name = "id_exam_paper")
    private ExamPaper examPaper;

    @ManyToOne
    @JoinColumn(name = "id_class_subject")
    private ClassSubject classSubject;
}
