package com.eshoppingzone.notification.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationDto {
    private Long notificationId;
    private Long customerId;
    private Long orderId;
    private String type;
    private String message;
    private LocalDateTime createdAt;
    private boolean isRead;
}
