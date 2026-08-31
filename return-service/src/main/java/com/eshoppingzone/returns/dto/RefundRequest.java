package com.eshoppingzone.returns.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefundRequest {
    private Long customerId;
    private Long orderId;
    private BigDecimal refundAmount;
    private List<MerchantSettlementItem> merchantReversions;
    private String reason;
}
