package com.taskmanager.api.notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {

    private Long notificationId;
    private Long userId;
    private String type;
    private String title;
    private String message;
    private Long referenceId;
    private String isRead;
    private LocalDateTime createdAt;
}
