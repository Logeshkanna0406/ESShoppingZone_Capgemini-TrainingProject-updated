package com.eshoppingzone.product.service;

import com.eshoppingzone.product.dto.CreateProductRequest;
import com.eshoppingzone.product.dto.ProductDto;
import com.eshoppingzone.product.dto.UpdateProductRequest;
import com.eshoppingzone.product.entity.Product;
import com.eshoppingzone.product.exception.ResourceNotFoundException;
import com.eshoppingzone.product.exception.UnauthorizedException;
import com.eshoppingzone.product.repository.ProductRepository;
import com.eshoppingzone.product.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product sampleProduct;
    private CreateProductRequest createRequest;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .productId(101L)
                .productType("Smartphone")
                .productName("Sample Phone")
                .category("Electronics")
                .rating(4.5)
                .numberOfRatings(10)
                .manufacturer("Sample Brand")
                .image("https://example.com/phone.jpg")
                .price(new BigDecimal("49999.00"))
                .description("Flagship phone")
                .specification("8GB RAM, 128GB Storage")
                .merchantId(3L)
                .active(true)
                .build();

        createRequest = CreateProductRequest.builder()
                .productType("Smartphone")
                .productName("Sample Phone")
                .category("Electronics")
                .manufacturer("Sample Brand")
                .image("https://example.com/phone.jpg")
                .price(new BigDecimal("49999.00"))
                .description("Flagship phone")
                .specification("8GB RAM, 128GB Storage")
                .merchantId(3L)
                .build();
    }

    @Test
    @DisplayName("Add Product - Success")
    void addProduct_Success() {
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        ProductDto result = productService.addProduct(createRequest);

        assertNotNull(result);
        assertEquals(101L, result.getProductId());
        assertEquals(new BigDecimal("49999.00"), result.getPrice());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Get Product By ID - Success")
    void getProductById_Success() {
        when(productRepository.findById(101L)).thenReturn(Optional.of(sampleProduct));

        ProductDto result = productService.getProductById(101L);

        assertNotNull(result);
        assertEquals("Sample Phone", result.getProductName());
    }

    @Test
    @DisplayName("Get Product By ID - Not Found Throws ResourceNotFoundException")
    void getProductById_NotFound_ThrowsException() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(999L));
    }

    @Test
    @DisplayName("Search Products - Case Insensitive Partial Match")
    void searchProducts_Success() {
        when(productRepository.searchProducts("phone")).thenReturn(List.of(sampleProduct));

        List<ProductDto> results = productService.searchProducts("phone");

        assertEquals(1, results.size());
        assertEquals("Sample Phone", results.get(0).getProductName());
    }

    @Test
    @DisplayName("Update Product - Unauthorized for different merchant")
    void updateProduct_WrongMerchant_ThrowsUnauthorized() {
        when(productRepository.findById(101L)).thenReturn(Optional.of(sampleProduct));

        UpdateProductRequest updateReq = UpdateProductRequest.builder()
                .productType("Smartphone")
                .productName("Sample Phone")
                .category("Electronics")
                .manufacturer("Sample Brand")
                .image("https://example.com/phone.jpg")
                .price(new BigDecimal("45000.00"))
                .description("Updated phone")
                .merchantId(999L) // wrong merchant
                .build();

        assertThrows(UnauthorizedException.class, () -> productService.updateProduct(101L, updateReq));
    }

    @Test
    @DisplayName("Delete Product - Admin or Owner Merchant Succeeds")
    void deleteProduct_OwnerMerchant_Succeeds() {
        when(productRepository.findById(101L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        assertDoesNotThrow(() -> productService.deleteProduct(101L, 3L, false));
        assertFalse(sampleProduct.isActive());
    }
}
