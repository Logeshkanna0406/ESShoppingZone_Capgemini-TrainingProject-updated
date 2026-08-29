package com.eshoppingzone.cart.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartDto {
    private Long cartId;
    private Long customerId;
    private List<CartItemDto> items;
    private BigDecimal totalPrice;
    private int totalItemCount;
}
