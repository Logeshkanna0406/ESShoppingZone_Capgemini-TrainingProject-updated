package com.eshoppingzone.order.service;

import com.eshoppingzone.order.dto.AssignDeliveryAgentRequest;
import com.eshoppingzone.order.dto.CreateOrderRequest;
import com.eshoppingzone.order.dto.OrderDto;
import com.eshoppingzone.order.dto.OrderStatusUpdateRequest;

import java.util.List;

public interface OrderService {
    OrderDto createOrder(CreateOrderRequest request);
    OrderDto getOrderById(Long id);
    List<OrderDto> getAllOrders();
    List<OrderDto> getOrdersByCustomerId(Long customerId);
    List<OrderDto> getOrdersByDeliveryAgentId(Long deliveryAgentId);
    List<OrderDto> getOrdersByMerchantId(Long merchantId);
    OrderDto updateOrderStatus(Long orderId, OrderStatusUpdateRequest request);
    OrderDto assignDeliveryAgent(Long orderId, AssignDeliveryAgentRequest request);
    OrderDto acceptDelivery(Long orderId, Long deliveryAgentId);
    OrderDto rejectDelivery(Long orderId, Long deliveryAgentId);
    OrderDto cancelOrder(Long orderId, Long requestingCustomerId, boolean isAdmin);
    com.eshoppingzone.order.dto.InvoiceDto getInvoice(Long orderId);
}
