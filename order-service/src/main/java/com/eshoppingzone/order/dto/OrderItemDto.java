package com.eshoppingzone.order.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemDto {
    private Long orderItemId;
    private Long productId;
    private Long merchantId;
    private String productName;
    private String image;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal subtotal;
}
