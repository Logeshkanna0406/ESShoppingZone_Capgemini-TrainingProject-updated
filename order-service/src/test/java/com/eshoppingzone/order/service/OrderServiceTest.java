package com.eshoppingzone.order.service;

import com.eshoppingzone.order.client.CartServiceClient;
import com.eshoppingzone.order.client.OrderClientDtos;
import com.eshoppingzone.order.client.ProductServiceClient;
import com.eshoppingzone.order.client.WalletServiceClient;
import com.eshoppingzone.order.dto.*;
import com.eshoppingzone.order.entity.*;
import com.eshoppingzone.order.exception.InvalidOrderException;
import com.eshoppingzone.order.messaging.OrderEventPublisher;
import com.eshoppingzone.order.repository.OrderItemRepository;
import com.eshoppingzone.order.repository.OrderRepository;
import com.eshoppingzone.order.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private CartServiceClient cartServiceClient;

    @Mock
    private ProductServiceClient productServiceClient;

    @Mock
    private WalletServiceClient walletServiceClient;

    @Mock
    private com.eshoppingzone.order.client.ProfileServiceClient profileServiceClient;

    @Mock
    private OrderEventPublisher eventPublisher;

    @InjectMocks
    private OrderServiceImpl orderService;

    private CreateOrderRequest createOrderRequest;
    private OrderClientDtos.CartResponseDto cartDto;
    private Order sampleOrder;

    @BeforeEach
    void setUp() {
        createOrderRequest = CreateOrderRequest.builder()
                .customerId(10L)
                .paymentMode(PaymentMode.WALLET)
                .address(OrderAddressDto.builder()
                        .fullName("Rahul Sharma")
                        .mobileNumber("9876543210")
                        .houseNumber("402")
                        .streetName("MG Road")
                        .city("Bengaluru")
                        .state("Karnataka")
                        .pincode("560038")
                        .build())
                .build();

        OrderClientDtos.CartItemResponseDto item1 = OrderClientDtos.CartItemResponseDto.builder()
                .productId(101L)
                .productName("Sample Phone")
                .price(new BigDecimal("1000.00"))
                .merchantId(3L)
                .quantity(2)
                .subtotal(new BigDecimal("2000.00"))
                .build();

        cartDto = OrderClientDtos.CartResponseDto.builder()
                .cartId(1L)
                .customerId(10L)
                .totalPrice(new BigDecimal("2000.00"))
                .items(List.of(item1))
                .build();

        sampleOrder = Order.builder()
                .orderId(501L)
                .customerId(10L)
                .orderDate(LocalDateTime.now())
                .totalAmount(new BigDecimal("2000.00"))
                .paymentMode(PaymentMode.WALLET)
                .paymentStatus(PaymentStatus.SUCCESS)
                .orderStatus(OrderStatus.ORDERED)
                .items(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("Create Order with Wallet Payment - Success")
    void createOrder_WalletPayment_Success() {
        when(cartServiceClient.getCartByCustomerId(10L)).thenReturn(cartDto);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            if (o.getOrderId() == null) o.setOrderId(501L);
            return o;
        });
        when(walletServiceClient.pay(any())).thenReturn(OrderClientDtos.PaymentResponseDto.builder().success(true).build());

        OrderDto result = orderService.createOrder(createOrderRequest);

        assertNotNull(result);
        assertEquals(501L, result.getOrderId());
        assertEquals(PaymentStatus.SUCCESS, result.getPaymentStatus());
        verify(cartServiceClient, times(1)).clearCart(10L);
        verify(eventPublisher, times(1)).publishEvent(eq("order.created"), any());
    }

    @Test
    @DisplayName("Create Order - Empty Cart Throws InvalidOrderException")
    void createOrder_EmptyCart_ThrowsException() {
        OrderClientDtos.CartResponseDto emptyCart = OrderClientDtos.CartResponseDto.builder()
                .cartId(1L)
                .customerId(10L)
                .totalPrice(BigDecimal.ZERO)
                .items(List.of())
                .build();

        when(cartServiceClient.getCartByCustomerId(10L)).thenReturn(emptyCart);

        assertThrows(InvalidOrderException.class, () -> orderService.createOrder(createOrderRequest));
    }

    @Test
    @DisplayName("Cancel Order - Allowed before SHIPPED and triggers refund for wallet payment")
    void cancelOrder_BeforeShipped_Success() {
        when(orderRepository.findById(501L)).thenReturn(Optional.of(sampleOrder));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDto canceled = orderService.cancelOrder(501L, 10L, false);

        assertEquals(OrderStatus.CANCELED, canceled.getOrderStatus());
        verify(walletServiceClient, times(1)).refund(any());
        verify(eventPublisher, times(1)).publishEvent(eq("order.canceled"), any());
    }

    @Test
    @DisplayName("Cancel Order - Rejected once SHIPPED")
    void cancelOrder_Shipped_ThrowsException() {
        sampleOrder.setOrderStatus(OrderStatus.SHIPPED);
        when(orderRepository.findById(501L)).thenReturn(Optional.of(sampleOrder));

        assertThrows(InvalidOrderException.class, () -> orderService.cancelOrder(501L, 10L, false));
    }

    @Test
    @DisplayName("Auto-assign delivery agent round-robin when available")
    void createOrder_AutoAssignDeliveryAgent() {
        when(cartServiceClient.getCartByCustomerId(10L)).thenReturn(cartDto);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            if (o.getOrderId() == null) o.setOrderId(501L);
            return o;
        });
        when(walletServiceClient.pay(any())).thenReturn(OrderClientDtos.PaymentResponseDto.builder().success(true).build());
        when(profileServiceClient.getProfilesByRole("DELIVERY_AGENT")).thenReturn(List.of(
                OrderClientDtos.ProfileResponseDto.builder().profileId(55L).fullName("Agent 1").build(),
                OrderClientDtos.ProfileResponseDto.builder().profileId(56L).fullName("Agent 2").build()
        ));

        OrderDto result = orderService.createOrder(createOrderRequest);

        assertNotNull(result);
        assertNotNull(result.getDeliveryAgentId());
        assertTrue(result.getDeliveryAgentId() == 55L || result.getDeliveryAgentId() == 56L);
    }
}
