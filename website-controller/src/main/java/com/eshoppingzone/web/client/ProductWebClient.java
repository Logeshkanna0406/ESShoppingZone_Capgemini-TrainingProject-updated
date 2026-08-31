package com.eshoppingzone.web.client;

import com.eshoppingzone.web.dto.WebDtos.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "product-service-client", url = "${services.product-service.url:http://localhost:8082}")
public interface ProductWebClient {

    @GetMapping("/api/products")
    List<ProductDto> getAllProducts();

    @GetMapping("/api/products/{id}")
    ProductDto getProductById(@PathVariable("id") Long id);

    @GetMapping("/api/products/search")
    List<ProductDto> searchProducts(@RequestParam(name = "query", required = false) String query);

    @GetMapping("/api/products/category/{category}")
    List<ProductDto> getProductsByCategory(@PathVariable("category") String category);

    @GetMapping("/api/products/type/{type}")
    List<ProductDto> getProductsByType(@PathVariable("type") String type);

    @GetMapping("/api/products/merchant/{merchantId}")
    List<ProductDto> getProductsByMerchant(@PathVariable("merchantId") Long merchantId);

    @PostMapping("/api/products")
    ProductDto addProduct(@RequestBody CreateProductRequestDto request);

    @PutMapping("/api/products/{id}")
    ProductDto updateProduct(@PathVariable("id") Long id, @RequestBody ProductDto request);

    @DeleteMapping("/api/products/{id}")
    void deleteProduct(@PathVariable("id") Long id,
                       @RequestParam(name = "merchantId", required = false) Long merchantId,
                       @RequestParam(name = "isAdmin", defaultValue = "false") boolean isAdmin);

    @PutMapping("/api/products/{id}/stock")
    ProductDto updateStock(@PathVariable("id") Long id, @RequestParam("stock") Integer stock);

    @GetMapping("/api/categories")
    com.eshoppingzone.web.dto.ApiResponse<List<com.eshoppingzone.web.dto.CategoryDto>> getActiveCategories();

    @GetMapping("/api/categories/all")
    com.eshoppingzone.web.dto.ApiResponse<List<com.eshoppingzone.web.dto.CategoryDto>> getAllCategories();

    @PostMapping("/api/categories")
    com.eshoppingzone.web.dto.ApiResponse<com.eshoppingzone.web.dto.CategoryDto> createCategory(@RequestBody com.eshoppingzone.web.dto.CreateCategoryRequest request);

    @DeleteMapping("/api/categories/{id}")
    com.eshoppingzone.web.dto.ApiResponse<Void> deleteCategory(@PathVariable("id") Long id);
}
