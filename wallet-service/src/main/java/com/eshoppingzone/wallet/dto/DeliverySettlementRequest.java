package com.eshoppingzone.wallet.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliverySettlementRequest {

    @NotNull(message = "Order ID is required")
    private Long orderId;

    @NotNull(message = "Total order amount is required")
    private BigDecimal totalAmount;

    @NotNull(message = "Merchant settlements are required")
    private List<MerchantSettlementItem> merchantSettlements;

    private Long deliveryAgentId;

    private Long adminId;
}
