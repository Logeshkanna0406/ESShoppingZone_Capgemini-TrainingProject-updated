package com.eshoppingzone.order.messaging;

import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderEvent implements Serializable {
    private String eventType; // ORDER_CREATED, ORDER_CONFIRMED, ORDER_CANCELED, ORDER_STATUS_UPDATED
    private Long orderId;
    private Long customerId;
    private BigDecimal totalAmount;
    private String paymentMode;
    private String orderStatus;
    private String message;
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
