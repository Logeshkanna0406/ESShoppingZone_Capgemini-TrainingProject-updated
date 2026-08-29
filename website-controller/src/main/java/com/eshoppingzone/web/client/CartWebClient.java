package com.eshoppingzone.web.client;

import com.eshoppingzone.web.dto.WebDtos.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "cart-service-client", url = "${services.cart-service.url:http://localhost:8083}")
public interface CartWebClient {

    @GetMapping("/api/carts/{customerId}")
    CartDto getCart(@PathVariable("customerId") Long customerId);

    @PostMapping("/api/carts/{customerId}/items")
    CartDto addItem(@PathVariable("customerId") Long customerId, @RequestBody AddToCartRequestDto request);

    @PutMapping("/api/carts/{customerId}/items/{productId}")
    CartDto updateQuantity(@PathVariable("customerId") Long customerId,
                           @PathVariable("productId") Long productId,
                           @RequestBody UpdateQuantityRequestDto request);

    @DeleteMapping("/api/carts/{customerId}/items/{productId}")
    CartDto removeItem(@PathVariable("customerId") Long customerId, @PathVariable("productId") Long productId);

    @DeleteMapping("/api/carts/{customerId}/clear")
    void clearCart(@PathVariable("customerId") Long customerId);
}
