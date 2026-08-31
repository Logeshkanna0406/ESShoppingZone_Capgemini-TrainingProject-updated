package com.eshoppingzone.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventPayloadDto {
    private String eventType;
    private Long orderId;
    private Long customerId;
    private BigDecimal amount;
    private String status;
    private String paymentMethod;
    private String description;
    private LocalDateTime timestamp;
}
