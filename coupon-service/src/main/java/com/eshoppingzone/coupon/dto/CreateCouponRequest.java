package com.eshoppingzone.coupon.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateCouponRequest {
    @NotBlank(message = "Coupon code is required")
    private String code;

    private String description;

    @NotNull(message = "Discount percentage is required")
    @Min(1) @Max(100)
    private Double discountPercent;

    private BigDecimal maxDiscountAmount;

    private BigDecimal minOrderAmount;

    private LocalDate expiryDate;
}

