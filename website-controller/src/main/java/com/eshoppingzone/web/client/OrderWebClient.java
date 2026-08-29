package com.eshoppingzone.web.client;

import com.eshoppingzone.web.dto.WebDtos.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "order-service-client", url = "${services.order-service.url:http://localhost:8084}")
public interface OrderWebClient {

    @PostMapping("/api/orders")
    OrderDto createOrder(@RequestBody CreateOrderRequestDto request);

    @GetMapping("/api/orders/{id}")
    OrderDto getOrderById(@PathVariable("id") Long id);

    @GetMapping("/api/orders/customer/{customerId}")
    List<OrderDto> getOrdersByCustomerId(@PathVariable("customerId") Long customerId);

    @GetMapping("/api/orders/delivery/{deliveryAgentId}")
    List<OrderDto> getOrdersByDeliveryAgent(@PathVariable("deliveryAgentId") Long deliveryAgentId);

    @GetMapping("/api/orders/admin/all")
    List<OrderDto> getAllOrdersForAdmin();

    @PutMapping("/api/orders/{id}/status")
    OrderDto updateOrderStatus(@PathVariable("id") Long id, @RequestBody OrderStatusUpdateDto request);

    @PostMapping("/api/orders/admin/{id}/assign/{deliveryAgentId}")
    OrderDto assignDeliveryAgent(@PathVariable("id") Long id, @PathVariable("deliveryAgentId") Long deliveryAgentId);

    @PostMapping("/api/orders/{id}/cancel")
    OrderDto cancelOrder(@PathVariable("id") Long id,
                         @RequestParam(name = "customerId", required = false) Long customerId,
                         @RequestParam(name = "isAdmin", defaultValue = "false") boolean isAdmin);
}
