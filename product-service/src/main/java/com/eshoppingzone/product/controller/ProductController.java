package com.eshoppingzone.product.controller;

import com.eshoppingzone.product.dto.ApiResponse;
import com.eshoppingzone.product.dto.CreateProductRequest;
import com.eshoppingzone.product.dto.ProductDto;
import com.eshoppingzone.product.dto.UpdateProductRequest;
import com.eshoppingzone.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "Product Catalog and Search Management Endpoints")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @Operation(summary = "Add a new product")
    public ResponseEntity<ProductDto> addProduct(@Valid @RequestBody CreateProductRequest request) {
        ProductDto created = productService.addProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @Operation(summary = "Get all active products")
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product details by ID")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Public case-insensitive partial match search for products")
    public ResponseEntity<List<ProductDto>> searchProducts(@RequestParam(name = "query", required = false) String query) {
        return ResponseEntity.ok(productService.searchProducts(query));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Get products by category (Electronics, Books, Apparel, etc.)")
    public ResponseEntity<List<ProductDto>> getProductsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(productService.getProductsByCategory(category));
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Get products by type")
    public ResponseEntity<List<ProductDto>> getProductsByType(@PathVariable String type) {
        return ResponseEntity.ok(productService.getProductsByType(type));
    }

    @GetMapping("/merchant/{merchantId}")
    @Operation(summary = "Get products belonging to a specific merchant")
    public ResponseEntity<List<ProductDto>> getProductsByMerchant(@PathVariable Long merchantId) {
        return ResponseEntity.ok(productService.getProductsByMerchant(merchantId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing product")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable Long id, @Valid @RequestBody UpdateProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete or deactivate a product")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id,
                                                           @RequestParam(name = "merchantId", required = false) Long merchantId,
                                                           @RequestParam(name = "isAdmin", defaultValue = "false") boolean isAdmin) {
        productService.deleteProduct(id, merchantId, isAdmin);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Product deactivated successfully")
                .build());
    }

    @PostMapping("/{id}/deduct-stock")
    @Operation(summary = "Deduct product inventory stock upon order placement")
    public ResponseEntity<ProductDto> deductStock(@PathVariable Long id, @RequestParam(defaultValue = "1") Integer quantity) {
        return ResponseEntity.ok(productService.deductStock(id, quantity));
    }

    @PutMapping("/{id}/stock")
    @Operation(summary = "Update product inventory stock")
    public ResponseEntity<ProductDto> updateStock(@PathVariable Long id, @RequestParam Integer stock) {
        return ResponseEntity.ok(productService.updateStock(id, stock));
    }
}
