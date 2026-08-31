package com.eshoppingzone.returns.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MerchantSettlementItem {
    private Long merchantId;
    private BigDecimal amount;
}
