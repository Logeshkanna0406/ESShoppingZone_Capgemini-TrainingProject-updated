package com.eshoppingzone.wallet.messaging;

import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletEvent implements Serializable {
    private String eventType; // WALLET_TOPUP, MERCHANT_SALE_CREDIT, MERCHANT_WITHDRAWAL, PAYMENT_SUCCESS, PAYMENT_FAILED, REFUND
    private Long ownerId;
    private String ownerType;
    private Long orderId;
    private BigDecimal amount;
    private String description;
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
