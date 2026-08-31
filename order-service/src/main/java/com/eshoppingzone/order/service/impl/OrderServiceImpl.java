package com.eshoppingzone.order.service.impl;

import com.eshoppingzone.order.client.CartServiceClient;
import com.eshoppingzone.order.client.OrderClientDtos;
import com.eshoppingzone.order.client.ProfileServiceClient;
import com.eshoppingzone.order.client.ProductServiceClient;
import com.eshoppingzone.order.client.WalletServiceClient;
import com.eshoppingzone.order.dto.*;
import com.eshoppingzone.order.entity.*;
import com.eshoppingzone.order.exception.InvalidOrderException;
import com.eshoppingzone.order.exception.PaymentFailedException;
import com.eshoppingzone.order.exception.ResourceNotFoundException;
import com.eshoppingzone.order.exception.UnauthorizedException;
import com.eshoppingzone.order.messaging.OrderEvent;
import com.eshoppingzone.order.messaging.OrderEventPublisher;
import com.eshoppingzone.order.repository.OrderItemRepository;
import com.eshoppingzone.order.repository.OrderRepository;
import com.eshoppingzone.order.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartServiceClient cartServiceClient;
    private final ProductServiceClient productServiceClient;
    private final WalletServiceClient walletServiceClient;
    private final ProfileServiceClient profileServiceClient;
    private final OrderEventPublisher eventPublisher;

    private final AtomicInteger deliveryAgentRoundRobinIndex = new AtomicInteger(0);

    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderItemRepository orderItemRepository,
                            CartServiceClient cartServiceClient,
                            ProductServiceClient productServiceClient,
                            WalletServiceClient walletServiceClient,
                            ProfileServiceClient profileServiceClient,
                            OrderEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartServiceClient = cartServiceClient;
        this.productServiceClient = productServiceClient;
        this.walletServiceClient = walletServiceClient;
        this.profileServiceClient = profileServiceClient;
        this.eventPublisher = eventPublisher;
    }

    private Long getNextDeliveryAgentId(Long excludeAgentId) {
        try {
            List<OrderClientDtos.ProfileResponseDto> agents = profileServiceClient.getProfilesByRole("DELIVERY_AGENT");
            if (agents != null && !agents.isEmpty()) {
                List<OrderClientDtos.ProfileResponseDto> availableAgents = agents;
                if (excludeAgentId != null && agents.size() > 1) {
                    availableAgents = agents.stream()
                            .filter(a -> !a.getProfileId().equals(excludeAgentId))
                            .collect(Collectors.toList());
                }
                if (!availableAgents.isEmpty()) {
                    int index = Math.abs(deliveryAgentRoundRobinIndex.getAndIncrement()) % availableAgents.size();
                    return availableAgents.get(index).getProfileId();
                }
            }
        } catch (Exception e) {
            // Profile service may be unavailable or no agents registered
        }
        return null;
    }

    @Override
    @Transactional
    public OrderDto createOrder(CreateOrderRequest request) {
        // 1. Fetch current cart
        OrderClientDtos.CartResponseDto cart;
        try {
            cart = cartServiceClient.getCartByCustomerId(request.getCustomerId());
        } catch (Exception e) {
            throw new InvalidOrderException("Unable to retrieve cart for customer #" + request.getCustomerId());
        }

        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new InvalidOrderException("Cannot place order with an empty cart");
        }

        OrderAddress address = OrderAddress.builder()
                .fullName(request.getAddress().getFullName())
                .mobileNumber(request.getAddress().getMobileNumber())
                .houseNumber(request.getAddress().getHouseNumber())
                .streetName(request.getAddress().getStreetName())
                .colonyName(request.getAddress().getColonyName())
                .city(request.getAddress().getCity())
                .state(request.getAddress().getState())
                .pincode(request.getAddress().getPincode())
                .build();

        // 2. Pre-create order record
        BigDecimal grossTotal = cart.getTotalPrice();
        BigDecimal discount = request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal netTotal = grossTotal.subtract(discount).max(BigDecimal.ZERO);

        Order order = Order.builder()
                .customerId(request.getCustomerId())
                .orderDate(LocalDateTime.now())
                .totalAmount(netTotal)
                .couponCode(request.getCouponCode())
                .discountAmount(discount)
                .paymentMode(request.getPaymentMode())
                .paymentStatus(PaymentStatus.PENDING)
                .orderStatus(OrderStatus.ORDERED)
                .address(address)
                .items(new ArrayList<>())
                .build();

        Order savedOrder = orderRepository.save(order);

        // 3. Map CartItems to OrderItems and calculate merchant settlements
        Map<Long, BigDecimal> merchantTotals = new HashMap<>();
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderClientDtos.CartItemResponseDto cartItem : cart.getItems()) {
            OrderItem orderItem = OrderItem.builder()
                    .productId(cartItem.getProductId())
                    .merchantId(cartItem.getMerchantId())
                    .productName(cartItem.getProductName())
                    .image(cartItem.getImage())
                    .unitPrice(cartItem.getPrice())
                    .quantity(cartItem.getQuantity())
                    .subtotal(cartItem.getSubtotal())
                    .order(savedOrder)
                    .build();
            orderItems.add(orderItem);

            merchantTotals.put(cartItem.getMerchantId(),
                    merchantTotals.getOrDefault(cartItem.getMerchantId(), BigDecimal.ZERO).add(cartItem.getSubtotal()));
        }

        savedOrder.getItems().addAll(orderItems);
        orderItemRepository.saveAll(orderItems);

        // 4. Handle Payment
        if (request.getPaymentMode() == PaymentMode.WALLET) {
            List<OrderClientDtos.MerchantSettlementItemDto> settlements = merchantTotals.entrySet().stream()
                    .map(e -> new OrderClientDtos.MerchantSettlementItemDto(e.getKey(), e.getValue()))
                    .collect(Collectors.toList());

            OrderClientDtos.PaymentRequestDto paymentRequest = OrderClientDtos.PaymentRequestDto.builder()
                    .customerId(request.getCustomerId())
                    .orderId(savedOrder.getOrderId())
                    .totalAmount(cart.getTotalPrice())
                    .merchantSettlements(settlements)
                    .build();

            try {
                OrderClientDtos.PaymentResponseDto paymentResponse = walletServiceClient.pay(paymentRequest);
                if (paymentResponse != null && paymentResponse.isSuccess()) {
                    savedOrder.setPaymentStatus(PaymentStatus.SUCCESS);
                } else {
                    savedOrder.setPaymentStatus(PaymentStatus.FAILED);
                    orderRepository.save(savedOrder);
                    throw new PaymentFailedException("Wallet payment failed");
                }
            } catch (Exception e) {
                savedOrder.setPaymentStatus(PaymentStatus.FAILED);
                orderRepository.save(savedOrder);
                throw new PaymentFailedException("Wallet payment failed: " + e.getMessage());
            }
        } else if (request.getPaymentMode() == PaymentMode.COD) {
            savedOrder.setPaymentStatus(PaymentStatus.PENDING);
        }

        // 5. Auto-assign delivery agent round-robin
        Long assignedAgentId = getNextDeliveryAgentId(null);
        if (assignedAgentId != null) {
            savedOrder.setDeliveryAgentId(assignedAgentId);
            savedOrder.setDeliveryAccepted(false);
        }

        savedOrder = orderRepository.save(savedOrder);

        // 6. Deduct product inventory stock
        for (OrderItem item : orderItems) {
            try {
                productServiceClient.deductStock(item.getProductId(), item.getQuantity());
            } catch (Exception ignored) {
            }
        }

        // 7. Clear cart
        try {
            cartServiceClient.clearCart(request.getCustomerId());
        } catch (Exception ignored) {
        }

        // 8. Publish event
        eventPublisher.publishEvent("order.created", OrderEvent.builder()
                .eventType("ORDER_CREATED")
                .orderId(savedOrder.getOrderId())
                .customerId(savedOrder.getCustomerId())
                .totalAmount(savedOrder.getTotalAmount())
                .paymentMode(savedOrder.getPaymentMode().name())
                .orderStatus(savedOrder.getOrderStatus().name())
                .message("Order #" + savedOrder.getOrderId() + " placed successfully (" + savedOrder.getPaymentMode() + ")")
                .build());

        return mapToDto(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return mapToDto(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAllByOrderByOrderDateDesc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByCustomerId(Long customerId) {
        return orderRepository.findByCustomerIdOrderByOrderDateDesc(customerId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByDeliveryAgentId(Long deliveryAgentId) {
        return orderRepository.findByDeliveryAgentIdOrderByOrderDateDesc(deliveryAgentId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderDto updateOrderStatus(Long orderId, OrderStatusUpdateRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (order.getOrderStatus() == OrderStatus.CANCELED) {
            throw new InvalidOrderException("Cannot update status of a canceled order");
        }

        if (request.getDeliveryAgentId() != null && !request.getDeliveryAgentId().equals(order.getDeliveryAgentId())) {
            throw new UnauthorizedException("Delivery agent is not assigned to this order");
        }

        order.setOrderStatus(request.getOrderStatus());
        if (request.getOrderStatus() == OrderStatus.DELIVERED) {
            if (order.getPaymentMode() == PaymentMode.COD) {
                order.setPaymentStatus(PaymentStatus.SUCCESS);
            }

            // Settle 90% Merchant, 5% Delivery Person, 5% Admin
            try {
                Map<Long, BigDecimal> merchantTotals = new HashMap<>();
                for (OrderItem item : order.getItems()) {
                    merchantTotals.put(item.getMerchantId(),
                            merchantTotals.getOrDefault(item.getMerchantId(), BigDecimal.ZERO).add(item.getSubtotal()));
                }

                List<OrderClientDtos.MerchantSettlementItemDto> settlements = merchantTotals.entrySet().stream()
                        .map(e -> new OrderClientDtos.MerchantSettlementItemDto(e.getKey(), e.getValue()))
                        .collect(Collectors.toList());

                OrderClientDtos.DeliverySettlementRequestDto deliverySettlement = OrderClientDtos.DeliverySettlementRequestDto.builder()
                        .orderId(order.getOrderId())
                        .totalAmount(order.getTotalAmount())
                        .merchantSettlements(settlements)
                        .deliveryAgentId(order.getDeliveryAgentId() != null ? order.getDeliveryAgentId() : request.getDeliveryAgentId())
                        .adminId(4L)
                        .build();

                walletServiceClient.settleDelivery(deliverySettlement);
            } catch (Exception ignored) {
            }
        }

        Order saved = orderRepository.save(order);

        eventPublisher.publishEvent("order.status.updated", OrderEvent.builder()
                .eventType("ORDER_STATUS_UPDATED")
                .orderId(saved.getOrderId())
                .customerId(saved.getCustomerId())
                .totalAmount(saved.getTotalAmount())
                .paymentMode(saved.getPaymentMode().name())
                .orderStatus(saved.getOrderStatus().name())
                .message("Order #" + saved.getOrderId() + " status updated to " + saved.getOrderStatus())
                .build());

        return mapToDto(saved);
    }

    @Override
    @Transactional
    public OrderDto assignDeliveryAgent(Long orderId, AssignDeliveryAgentRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        order.setDeliveryAgentId(request.getDeliveryAgentId());
        Order saved = orderRepository.save(order);
        return mapToDto(saved);
    }

    @Override
    @Transactional
    public OrderDto cancelOrder(Long orderId, Long requestingCustomerId, boolean isAdmin) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (!isAdmin && requestingCustomerId != null && !order.getCustomerId().equals(requestingCustomerId)) {
            throw new UnauthorizedException("You are not authorized to cancel this order");
        }

        if (order.getOrderStatus() == OrderStatus.SHIPPED || order.getOrderStatus() == OrderStatus.DELIVERED) {
            throw new InvalidOrderException("Cannot cancel order once it has been " + order.getOrderStatus());
        }

        if (order.getOrderStatus() == OrderStatus.CANCELED) {
            throw new InvalidOrderException("Order is already canceled");
        }

        // Refund customer wallet if wallet payment succeeded
        if (order.getPaymentMode() == PaymentMode.WALLET && order.getPaymentStatus() == PaymentStatus.SUCCESS) {
            Map<Long, BigDecimal> merchantTotals = new HashMap<>();
            for (OrderItem item : order.getItems()) {
                merchantTotals.put(item.getMerchantId(),
                        merchantTotals.getOrDefault(item.getMerchantId(), BigDecimal.ZERO).add(item.getSubtotal()));
            }

            List<OrderClientDtos.MerchantSettlementItemDto> reversions = merchantTotals.entrySet().stream()
                    .map(e -> new OrderClientDtos.MerchantSettlementItemDto(e.getKey(), e.getValue()))
                    .collect(Collectors.toList());

            OrderClientDtos.RefundRequestDto refundReq = OrderClientDtos.RefundRequestDto.builder()
                    .customerId(order.getCustomerId())
                    .orderId(order.getOrderId())
                    .refundAmount(order.getTotalAmount())
                    .merchantReversions(reversions)
                    .reason("Order cancellation before shipping")
                    .build();

            try {
                walletServiceClient.refund(refundReq);
                order.setPaymentStatus(PaymentStatus.REFUNDED);
            } catch (Exception e) {
                // Keep record but mark refund status
            }
        }

        order.setOrderStatus(OrderStatus.CANCELED);
        Order saved = orderRepository.save(order);

        eventPublisher.publishEvent("order.canceled", OrderEvent.builder()
                .eventType("ORDER_CANCELED")
                .orderId(saved.getOrderId())
                .customerId(saved.getCustomerId())
                .totalAmount(saved.getTotalAmount())
                .paymentMode(saved.getPaymentMode().name())
                .orderStatus("CANCELED")
                .message("Order #" + saved.getOrderId() + " has been canceled")
                .build());

        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByMerchantId(Long merchantId) {
        return orderRepository.findByMerchantId(merchantId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderDto acceptDelivery(Long orderId, Long deliveryAgentId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        order.setDeliveryAgentId(deliveryAgentId);
        order.setDeliveryAccepted(true);
        Order saved = orderRepository.save(order);
        return mapToDto(saved);
    }

    @Override
    @Transactional
    public OrderDto rejectDelivery(Long orderId, Long deliveryAgentId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        Long nextAgentId = getNextDeliveryAgentId(deliveryAgentId);
        order.setDeliveryAgentId(nextAgentId);
        order.setDeliveryAccepted(false);
        Order saved = orderRepository.save(order);
        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public com.eshoppingzone.order.dto.InvoiceDto getInvoice(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        OrderDto dto = mapToDto(order);

        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItem item : order.getItems()) {
            subtotal = subtotal.add(item.getSubtotal());
        }

        BigDecimal discount = order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.05)).setScale(2, java.math.RoundingMode.HALF_UP); // 5% GST

        return com.eshoppingzone.order.dto.InvoiceDto.builder()
                .invoiceNumber("INV-" + order.getOrderId() + "-" + System.currentTimeMillis() % 100000)
                .orderId(order.getOrderId())
                .invoiceDate(order.getOrderDate())
                .customerId(order.getCustomerId())
                .customerName(order.getAddress() != null ? order.getAddress().getFullName() : "Valued Customer")
                .billingAddress(dto.getAddress())
                .shippingAddress(dto.getAddress())
                .paymentMethod(order.getPaymentMode() != null ? order.getPaymentMode().name() : "N/A")
                .paymentStatus(order.getPaymentStatus() != null ? order.getPaymentStatus().name() : "PENDING")
                .orderStatus(order.getOrderStatus() != null ? order.getOrderStatus().name() : "ORDERED")
                .items(dto.getItems())
                .subTotal(subtotal)
                .discountAmount(discount)
                .couponCode(order.getCouponCode())
                .taxAmount(tax)
                .shippingFee(BigDecimal.ZERO) // Free Shipping
                .totalAmount(order.getTotalAmount())
                .build();
    }

    private OrderDto mapToDto(Order order) {
        OrderAddressDto addrDto = null;
        if (order.getAddress() != null) {
            addrDto = OrderAddressDto.builder()
                    .fullName(order.getAddress().getFullName())
                    .mobileNumber(order.getAddress().getMobileNumber())
                    .houseNumber(order.getAddress().getHouseNumber())
                    .streetName(order.getAddress().getStreetName())
                    .colonyName(order.getAddress().getColonyName())
                    .city(order.getAddress().getCity())
                    .state(order.getAddress().getState())
                    .pincode(order.getAddress().getPincode())
                    .build();
        }

        List<OrderItemDto> itemDtos = order.getItems() != null ?
                order.getItems().stream().map(this::mapToItemDto).collect(Collectors.toList()) :
                new ArrayList<>();

        return OrderDto.builder()
                .orderId(order.getOrderId())
                .orderDate(order.getOrderDate())
                .customerId(order.getCustomerId())
                .totalAmount(order.getTotalAmount())
                .paymentMode(order.getPaymentMode())
                .paymentStatus(order.getPaymentStatus())
                .orderStatus(order.getOrderStatus())
                .deliveryAgentId(order.getDeliveryAgentId())
                .deliveryAccepted(order.getDeliveryAccepted() != null ? order.getDeliveryAccepted() : false)
                .couponCode(order.getCouponCode())
                .discountAmount(order.getDiscountAmount())
                .address(addrDto)
                .items(itemDtos)
                .build();
    }

    private OrderItemDto mapToItemDto(OrderItem item) {
        return OrderItemDto.builder()
                .orderItemId(item.getOrderItemId())
                .productId(item.getProductId())
                .merchantId(item.getMerchantId())
                .productName(item.getProductName())
                .image(item.getImage())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build();
    }
}
