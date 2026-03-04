package udpm.hn.server.entity;

import com.nimbusds.openid.connect.sdk.SubjectType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.Nationalized;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.EntityProperties;
import java.io.Serializable;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Table(name = "subject")
@DynamicUpdate
public class
Subject extends PrimaryEntity implements Serializable {

    @Column(name = "name", length = EntityProperties.LENGTH_NAME)
    @Nationalized
    private String name;

    @Column(name = "subject_code", length = EntityProperties.LENGTH_NAME)
    @Nationalized
    private String subjectCode;

    @Column(name = "subject_type")
    @Enumerated(EnumType.STRING)
    @Nationalized
    private SubjectType subjectType;

    @Column(name = "created_time")
    private Long createdTime;

    @ManyToOne
    @JoinColumn(name = "id_department")
    private Department department;


}

