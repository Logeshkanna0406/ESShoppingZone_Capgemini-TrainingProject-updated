package com.eshoppingzone.wallet.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {
    private boolean success;
    private String transactionId;
    private Long orderId;
    private BigDecimal amountPaid;
    private BigDecimal remainingCustomerBalance;
    private String message;
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
