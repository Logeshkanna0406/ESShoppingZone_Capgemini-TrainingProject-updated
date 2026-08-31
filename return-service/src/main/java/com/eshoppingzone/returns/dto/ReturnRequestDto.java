package com.eshoppingzone.returns.dto;

import com.eshoppingzone.returns.entity.ReturnStatus;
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
public class ReturnRequestDto {
    private Long id;
    private Long orderId;
    private Long customerId;
    private String reason;
    private String comments;
    private BigDecimal refundAmount;
    private ReturnStatus status;
    private String adminNotes;
    private LocalDateTime requestedAt;
    private LocalDateTime updatedAt;
}
