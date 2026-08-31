package com.eshoppingzone.web.dto;

import com.eshoppingzone.web.dto.WebDtos.OrderItemDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceDto {
    private String invoiceNumber;
    private Long orderId;
    private LocalDateTime invoiceDate;
    private Long customerId;
    private String customerName;
    private OrderAddressDto billingAddress;
    private OrderAddressDto shippingAddress;
    private String paymentMethod;
    private String paymentStatus;
    private String orderStatus;
    private List<OrderItemDto> items;
    private BigDecimal subTotal;
    private BigDecimal discountAmount;
    private String couponCode;
    private BigDecimal taxAmount;
    private BigDecimal shippingFee;
    private BigDecimal totalAmount;
}
