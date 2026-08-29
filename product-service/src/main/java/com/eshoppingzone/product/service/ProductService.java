package com.eshoppingzone.product.service;

import com.eshoppingzone.product.dto.CreateProductRequest;
import com.eshoppingzone.product.dto.ProductDto;
import com.eshoppingzone.product.dto.UpdateProductRequest;

import java.util.List;

public interface ProductService {
    ProductDto addProduct(CreateProductRequest request);
    List<ProductDto> getAllProducts();
    ProductDto getProductById(Long id);
    List<ProductDto> searchProducts(String query);
    List<ProductDto> getProductsByCategory(String category);
    List<ProductDto> getProductsByType(String type);
    List<ProductDto> getProductsByMerchant(Long merchantId);
    ProductDto updateProduct(Long id, UpdateProductRequest request);
    void deleteProduct(Long id, Long requestingMerchantId, boolean isAdmin);
    ProductDto deductStock(Long id, Integer quantity);
    ProductDto updateStock(Long id, Integer newStock);
}
