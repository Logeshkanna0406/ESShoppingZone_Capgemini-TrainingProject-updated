package com.eshoppingzone.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponseDto {
    private Long productId;
    private String productType;
    private String productName;
    private String category;
    private String image;
    private BigDecimal price;
    private Long merchantId;
    private Integer stockQuantity;
    private boolean active;
}
