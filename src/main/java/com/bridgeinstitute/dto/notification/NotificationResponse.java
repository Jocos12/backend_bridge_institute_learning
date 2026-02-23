package com.bridgeinstitute.dto.notification;

import com.bridgeinstitute.entity.Notification;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponse {

    private Long id;
    private String subject;
    private String body;
    private Notification.NotificationType type;
    private Boolean sent;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
}
