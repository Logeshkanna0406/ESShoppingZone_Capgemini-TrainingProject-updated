package com.eshoppingzone.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service", url = "${services.product-service.url:http://localhost:8082}")
public interface ProductServiceClient {

    @GetMapping("/api/products/{id}")
    OrderClientDtos.ProductResponseDto getProductById(@PathVariable("id") Long id);

    @org.springframework.web.bind.annotation.PostMapping("/api/products/{id}/deduct-stock")
    OrderClientDtos.ProductResponseDto deductStock(@PathVariable("id") Long id, @org.springframework.web.bind.annotation.RequestParam("quantity") Integer quantity);
}
