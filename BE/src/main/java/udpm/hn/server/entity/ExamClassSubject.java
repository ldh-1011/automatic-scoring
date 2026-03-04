package udpm.hn.server.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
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
@Table(name = "exam_class_subject")
public class ExamClassSubject extends PrimaryEntity implements Serializable  {
    @ManyToOne
    @JoinColumn(name = "id_exam")
    private ExamPaper examPaper;

    @ManyToOne
    @JoinColumn(name = "id_class_subject")
    private ClassSubject classSubject;
}
