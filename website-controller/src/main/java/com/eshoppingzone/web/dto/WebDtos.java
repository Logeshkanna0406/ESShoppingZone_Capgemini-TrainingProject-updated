package com.eshoppingzone.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class WebDtos {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AuthResponseDto implements Serializable {
        private boolean success;
        private String message;
        private String token;
        private String role;
        private Long userId;
        private String username;
        private String fullName;
        private String mobileNumber;
        private String email;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LoginRequestDto {
        @NotBlank(message = "Username or Email is required")
        private String usernameOrEmail;

        @NotBlank(message = "Password is required")
        private String password;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RegisterRequestDto {
        @NotBlank(message = "Username is required")
        private String username;

        @NotBlank(message = "Full name is required")
        private String fullName;

        @NotBlank(message = "Email is required")
        private String email;

        private String mobileNumber;
        private String about;
        private LocalDate dateOfBirth;
        private String gender;
        private String image;
        private String role;

        @NotBlank(message = "Password is required")
        private String password;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProfileDto implements Serializable {
        private Long profileId;
        private String username;
        private String fullName;
        private String image;
        private String email;
        private String mobileNumber;
        private String about;
        private LocalDate dateOfBirth;
        private String gender;
        private String role;
        private boolean active;
        private List<AddressDto> addresses;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AddressDto implements Serializable {
        private Long addressId;
        private String fullName;
        private String mobileNumber;
        @NotBlank(message = "House number is required")
        private String houseNumber;
        @NotBlank(message = "Street name is required")
        private String streetName;
        private String colonyName;
        @NotBlank(message = "City is required")
        private String city;
        @NotBlank(message = "State is required")
        private String state;
        @NotBlank(message = "Pincode is required")
        private String pincode;
        private Long customerId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProductDto implements Serializable {
        private Long productId;
        private String productType;
        private String productName;
        private String category;
        private Double rating;
        private Integer numberOfRatings;
        private String manufacturer;
        private String image;
        private BigDecimal price;
        private String description;
        private String specification;
        private Long merchantId;
        private Integer stockQuantity;
        private boolean active;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateProductRequestDto {
        @NotBlank(message = "Product type is required")
        private String productType;
        @NotBlank(message = "Product name is required")
        private String productName;
        @NotBlank(message = "Category is required")
        private String category;
        @NotBlank(message = "Manufacturer is required")
        private String manufacturer;
        @NotBlank(message = "Image URL is required")
        private String image;
        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be positive")
        private BigDecimal price;
        @NotBlank(message = "Description is required")
        private String description;
        private String specification;
        private Long merchantId;
        private Integer stockQuantity;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CartDto implements Serializable {
        private Long cartId;
        private Long customerId;
        private List<CartItemDto> items;
        private BigDecimal totalPrice;
        private int totalItemCount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CartItemDto implements Serializable {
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

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AddToCartRequestDto {
        private Long productId;
        private Integer quantity;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdateQuantityRequestDto {
        private Integer quantity;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderDto implements Serializable {
        private Long orderId;
        private LocalDateTime orderDate;
        private Long customerId;
        private BigDecimal totalAmount;
        private String paymentMode;
        private String paymentStatus;
        private String orderStatus;
        private Long deliveryAgentId;
        private AddressDto address;
        private List<OrderItemDto> items;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderItemDto implements Serializable {
        private Long orderItemId;
        private Long productId;
        private Long merchantId;
        private String productName;
        private String image;
        private BigDecimal unitPrice;
        private Integer quantity;
        private BigDecimal subtotal;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateOrderRequestDto {
        private Long customerId;
        private String paymentMode;
        private AddressDto address;
        private String couponCode;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WalletDto implements Serializable {
        private Long walletId;
        private Long ownerId;
        private String ownerType;
        private BigDecimal balance;
        private List<StatementDto> statements;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StatementDto implements Serializable {
        private Long statementId;
        private Long walletId;
        private String transactionType;
        private BigDecimal amount;
        private LocalDateTime dateTime;
        private Long orderId;
        private String transactionRemarks;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AddMoneyRequestDto {
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "1.00", message = "Amount must be at least ₹1")
        private BigDecimal amount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WithdrawRequestDto {
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "1.00", message = "Amount must be at least ₹1")
        private BigDecimal amount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class NotificationDto implements Serializable {
        private Long notificationId;
        private Long customerId;
        private Long orderId;
        private String type;
        private String message;
        private LocalDateTime createdAt;
        private boolean isRead;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserStatusUpdateDto {
        private boolean active;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderStatusUpdateDto {
        private String orderStatus;
        private Long deliveryAgentId;
    }
}
