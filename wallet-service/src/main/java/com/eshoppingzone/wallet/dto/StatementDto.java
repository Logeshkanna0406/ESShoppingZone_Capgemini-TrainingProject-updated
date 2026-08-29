package com.eshoppingzone.wallet.dto;

import com.eshoppingzone.wallet.entity.TransactionType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatementDto {
    private Long statementId;
    private Long walletId;
    private TransactionType transactionType;
    private BigDecimal amount;
    private LocalDateTime dateTime;
    private Long orderId;
    private String transactionRemarks;
}
