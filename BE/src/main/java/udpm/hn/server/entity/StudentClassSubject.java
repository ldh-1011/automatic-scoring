package udpm.hn.server.entity;

import jakarta.persistence.*;
import lombok.*;
import udpm.hn.server.entity.base.PrimaryEntity;

import java.io.Serializable;
import java.time.LocalDateTime;
@Entity
@Table(name = "student_class_subject")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentClassSubject extends PrimaryEntity implements Serializable {

    @ManyToOne
    @JoinColumn(name = "id_student")
    private Student student;

    @ManyToOne
    @JoinColumn(name = "id_class_subject")
    private ClassSubject classSubject;

    @Column(name = "submission_date")
    private LocalDateTime submissionDate;
}
