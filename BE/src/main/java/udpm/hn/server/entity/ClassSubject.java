package udpm.hn.server.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.Nationalized;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.EntityProperties;
import udpm.hn.server.infrastructure.constant.study;

import java.io.Serializable;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@DynamicUpdate
@Table(name = "class_subject")
public class ClassSubject extends PrimaryEntity implements Serializable {

    @Column(name = "class_subject_code", length = EntityProperties.LENGTH_NAME)
    @Nationalized
    private String classSubjectCode;

    @Column(name = "day")
    private Long day;

    @Enumerated(EnumType.STRING)
    @Column(name = "study")
    private study study;

    @ManyToOne
    @JoinColumn(name = "id_subject")
    private Subject subject;

    @ManyToOne
    @JoinColumn(name = "id_block")
    private Block block;

    @ManyToOne
    @JoinColumn(name = "id_staff")
    private Staff staff;

    @ManyToOne
    @JoinColumn(name = "id_facility")
    private Facility facility;
}

