package com.eshoppingzone.returns.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateReturnRequest {
    @NotNull(message = "Order ID is required")
    private Long orderId;

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotBlank(message = "Reason is required")
    private String reason;

    private String comments;

    @NotNull(message = "Refund amount is required")
    @DecimalMin("0.01")
    private BigDecimal refundAmount;
}
