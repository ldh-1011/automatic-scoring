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
@Table(name = "submission_history")
public class SubmissionHistory extends PrimaryEntity implements Serializable {

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "link_file")
    private String linkFile;

    @Column(name = "impact_type")
    private String impactType;

    @ManyToOne
    @JoinColumn(name = "id_exam_paper")
    private ExamPaper ExamPaper;
}
