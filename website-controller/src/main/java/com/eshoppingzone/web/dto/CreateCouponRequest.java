package com.eshoppingzone.web.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateCouponRequest {
    private String code;
    private String description;
    private Double discountPercent;
    private Double discountValue;
    private String discountType;
    private BigDecimal maxDiscountAmount;
    private BigDecimal minOrderAmount;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate expiryDate;

    public Double getDiscountPercent() {
        if (discountPercent != null) return discountPercent;
        if (discountValue != null) return discountValue;
        return 10.0;
    }
}

