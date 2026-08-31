package com.eshoppingzone.order.dto;

import com.eshoppingzone.order.entity.OrderStatus;
import com.eshoppingzone.order.entity.PaymentMode;
import com.eshoppingzone.order.entity.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDto {
    private Long orderId;
    private LocalDateTime orderDate;
    private Long customerId;
    private BigDecimal totalAmount;
    private PaymentMode paymentMode;
    private PaymentStatus paymentStatus;
    private OrderStatus orderStatus;
    private Long deliveryAgentId;
    private Boolean deliveryAccepted;
    private String couponCode;
    private BigDecimal discountAmount;
    private OrderAddressDto address;
    private List<OrderItemDto> items;
}
