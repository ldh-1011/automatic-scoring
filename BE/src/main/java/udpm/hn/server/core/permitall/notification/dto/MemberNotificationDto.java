package udpm.hn.server.core.permitall.notification.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MemberNotificationDto {
    private String id;
    private String content;
    private Integer status;
    private String url;
    private LocalDateTime createdDate;
}
