package com.eshoppingzone.notification.service;

import com.eshoppingzone.notification.dto.EventPayloadDto;
import com.eshoppingzone.notification.dto.NotificationDto;

import java.util.List;

public interface NotificationService {
    void processIncomingEvent(EventPayloadDto event);
    List<NotificationDto> getNotificationsByCustomerId(Long customerId);
    NotificationDto markAsRead(Long notificationId);
    void markAllAsRead(Long customerId);
    NotificationDto sendDirectNotification(Long recipientId, String title, String message, String type);
}
