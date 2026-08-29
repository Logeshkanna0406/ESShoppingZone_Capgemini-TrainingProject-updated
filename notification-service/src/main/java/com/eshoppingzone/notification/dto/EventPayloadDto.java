package com.eshoppingzone.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventPayloadDto implements Serializable {
    private String eventType;
    private Long orderId;
    private Long customerId;
    private Long ownerId;
    private String ownerType;
    private BigDecimal amount;
    private BigDecimal totalAmount;
    private String paymentMode;
    private String orderStatus;
    private String message;
    private String description;
    private LocalDateTime timestamp;
}
