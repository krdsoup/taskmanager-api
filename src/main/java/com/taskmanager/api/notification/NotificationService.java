package com.taskmanager.api.notification;

import com.taskmanager.api.common.BaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService extends BaseService {

    private final NotificationMapper notificationMapper;

    public void createNotification(Long userId, String type, String title, String message, Long referenceId) {
        NotificationDTO notification = NotificationDTO.builder()
                .userId(userId)
                .type(type)
                .title(title)
                .message(message)
                .referenceId(referenceId)
                .isRead("N")
                .build();
        notificationMapper.insert(notification);
        log.info("Notification created for user {}: {}", userId, title);
    }

    public List<NotificationDTO> getMyNotifications(Long userId) {
        return notificationMapper.findByUserId(userId);
    }

    public int countUnread(Long userId) {
        return notificationMapper.countUnread(userId);
    }

    public void markAsRead(Long notificationId) {
        notificationMapper.markAsRead(notificationId);
    }

    public void markAllAsRead(Long userId) {
        notificationMapper.markAllAsRead(userId);
    }
}
