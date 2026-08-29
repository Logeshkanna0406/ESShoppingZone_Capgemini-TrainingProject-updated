package com.eshoppingzone.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "cart-service", url = "${services.cart-service.url:http://localhost:8083}")
public interface CartServiceClient {

    @GetMapping("/api/carts/{customerId}")
    OrderClientDtos.CartResponseDto getCartByCustomerId(@PathVariable("customerId") Long customerId);

    @DeleteMapping("/api/carts/{customerId}/clear")
    void clearCart(@PathVariable("customerId") Long customerId);
}
