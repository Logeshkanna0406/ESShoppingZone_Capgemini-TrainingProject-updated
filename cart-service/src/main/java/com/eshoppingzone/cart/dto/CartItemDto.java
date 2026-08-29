package com.eshoppingzone.cart.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItemDto {
    private Long cartItemId;
    private Long productId;
    private String productName;
    private String image;
    private BigDecimal price;
    private Long merchantId;
    private Integer quantity;
    private Integer stockQuantity;
    private BigDecimal subtotal;
}
