package com.eshoppingzone.notification.service.impl;

import com.eshoppingzone.notification.dto.EventPayloadDto;
import com.eshoppingzone.notification.dto.NotificationDto;
import com.eshoppingzone.notification.entity.Notification;
import com.eshoppingzone.notification.exception.ResourceNotFoundException;
import com.eshoppingzone.notification.repository.NotificationRepository;
import com.eshoppingzone.notification.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public void processIncomingEvent(EventPayloadDto event) {
        Long targetUserId = event.getCustomerId() != null ? event.getCustomerId() : event.getOwnerId();
        if (targetUserId == null) {
            return;
        }

        String msg = event.getMessage() != null ? event.getMessage() : event.getDescription();
        if (msg == null || msg.isEmpty()) {
            msg = "Update on " + event.getEventType();
        }

        Notification notification = Notification.builder()
                .customerId(targetUserId)
                .orderId(event.getOrderId())
                .type(event.getEventType())
                .message(msg)
                .createdAt(LocalDateTime.now())
                .isRead(false)
                .build();

        notificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> getNotificationsByCustomerId(Long customerId) {
        return notificationRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public NotificationDto markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));

        notification.setRead(true);
        Notification saved = notificationRepository.save(notification);
        return mapToDto(saved);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long customerId) {
        List<Notification> unread = notificationRepository.findByCustomerIdAndIsReadFalseOrderByCreatedAtDesc(customerId);
        for (Notification n : unread) {
            n.setRead(true);
        }
        notificationRepository.saveAll(unread);
    }

    @Override
    @Transactional
    public NotificationDto sendDirectNotification(Long recipientId, String title, String message, String type) {
        Notification notification = Notification.builder()
                .customerId(recipientId)
                .type(type != null ? type : "ALERT")
                .message((title != null ? "[" + title + "] " : "") + message)
                .createdAt(LocalDateTime.now())
                .isRead(false)
                .build();
        Notification saved = notificationRepository.save(notification);
        return mapToDto(saved);
    }

    private NotificationDto mapToDto(Notification notification) {
        return NotificationDto.builder()
                .notificationId(notification.getNotificationId())
                .customerId(notification.getCustomerId())
                .orderId(notification.getOrderId())
                .type(notification.getType())
                .message(notification.getMessage())
                .createdAt(notification.getCreatedAt())
                .isRead(notification.isRead())
                .build();
    }
}
