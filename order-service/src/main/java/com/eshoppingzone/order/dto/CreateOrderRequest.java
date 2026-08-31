package com.eshoppingzone.order.dto;

import com.eshoppingzone.order.entity.PaymentMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderRequest {

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Payment mode is required (WALLET or COD)")
    private PaymentMode paymentMode;

    @NotNull(message = "Delivery address is required")
    @Valid
    private OrderAddressDto address;

    private String couponCode;

    private java.math.BigDecimal discountAmount;
}
