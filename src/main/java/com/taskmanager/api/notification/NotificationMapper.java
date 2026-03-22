package com.taskmanager.api.notification;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NotificationMapper {

    void insert(NotificationDTO notification);

    List<NotificationDTO> findByUserId(@Param("userId") Long userId);

    int countUnread(@Param("userId") Long userId);

    void markAsRead(@Param("notificationId") Long notificationId);

    void markAllAsRead(@Param("userId") Long userId);
}
