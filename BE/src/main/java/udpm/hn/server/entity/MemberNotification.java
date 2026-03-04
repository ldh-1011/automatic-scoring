package udpm.hn.server.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import udpm.hn.server.entity.base.PrimaryEntity;
import udpm.hn.server.infrastructure.constant.EntityProperties;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Table(name = "member_notification")
public class MemberNotification extends PrimaryEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ManyToOne
    @JoinColumn(name = "id_notification")
    private Notification notification ;


    @Column(name = "member_id", length = EntityProperties.LENGTH_ID)
    private String memberId;
    @Column(name = "content")
    private String content;
    @Column(name = "url")
    private String url;
    @Column(name = "created_date")
    @Override
    public Long getCreatedDate() {
        return super.getCreatedDate();
    }

    /**
     * Convert the stored timestamp to LocalDateTime
     */
    public LocalDateTime getCreatedDateTime() {
        return getCreatedDate() != null ? 
            Instant.ofEpochMilli(getCreatedDate())
                  .atZone(ZoneId.systemDefault())
                  .toLocalDateTime() : 
            null;
    }
}
