package com.eshoppingzone.returns.client;

import com.eshoppingzone.returns.dto.OrderDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "order-service", url = "${services.order-service.url:http://localhost:8084}")
public interface OrderServiceClient {

    @GetMapping("/api/orders/{id}")
    OrderDto getOrderById(@PathVariable("id") Long id);

    @org.springframework.web.bind.annotation.PutMapping("/api/orders/{id}/status")
    OrderDto updateOrderStatus(@PathVariable("id") Long id, @org.springframework.web.bind.annotation.RequestBody com.eshoppingzone.returns.dto.OrderStatusUpdateRequest request);
}
