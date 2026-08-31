package com.eshoppingzone.order.client;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

public class OrderClientDtos {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CartResponseDto {
        private Long cartId;
        private Long customerId;
        private List<CartItemResponseDto> items;
        private BigDecimal totalPrice;
        private int totalItemCount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CartItemResponseDto {
        private Long cartItemId;
        private Long productId;
        private String productName;
        private String image;
        private BigDecimal price;
        private Long merchantId;
        private Integer quantity;
        private BigDecimal subtotal;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MerchantSettlementItemDto {
        private Long merchantId;
        private BigDecimal amount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PaymentRequestDto {
        private Long customerId;
        private Long orderId;
        private BigDecimal totalAmount;
        private List<MerchantSettlementItemDto> merchantSettlements;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PaymentResponseDto {
        private boolean success;
        private String transactionId;
        private Long orderId;
        private BigDecimal amountPaid;
        private BigDecimal remainingCustomerBalance;
        private String message;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RefundRequestDto {
        private Long customerId;
        private Long orderId;
        private BigDecimal refundAmount;
        private List<MerchantSettlementItemDto> merchantReversions;
        private String reason;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProductResponseDto {
        private Long productId;
        private String productName;
        private BigDecimal price;
        private Long merchantId;
        private boolean active;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DeliverySettlementRequestDto {
        private Long orderId;
        private BigDecimal totalAmount;
        private List<MerchantSettlementItemDto> merchantSettlements;
        private Long deliveryAgentId;
        private Long adminId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProfileResponseDto {
        private Long profileId;
        private String fullName;
        private String email;
        private String mobileNumber;
        private String role;
    }
}
