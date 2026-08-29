package com.eshoppingzone.product.service.impl;

import com.eshoppingzone.product.dto.CreateProductRequest;
import com.eshoppingzone.product.dto.ProductDto;
import com.eshoppingzone.product.dto.UpdateProductRequest;
import com.eshoppingzone.product.entity.Product;
import com.eshoppingzone.product.exception.ResourceNotFoundException;
import com.eshoppingzone.product.exception.UnauthorizedException;
import com.eshoppingzone.product.repository.ProductRepository;
import com.eshoppingzone.product.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public ProductDto addProduct(CreateProductRequest request) {
        Product product = Product.builder()
                .productType(request.getProductType())
                .productName(request.getProductName())
                .category(request.getCategory())
                .rating(4.5)
                .numberOfRatings(1)
                .manufacturer(request.getManufacturer())
                .image(request.getImage())
                .price(request.getPrice())
                .description(request.getDescription())
                .specification(request.getSpecification())
                .merchantId(request.getMerchantId())
                .stockQuantity(request.getStockQuantity() != null ? request.getStockQuantity() : 10)
                .active(true)
                .build();

        Product saved = productRepository.save(product);
        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getAllProducts() {
        return productRepository.findByActiveTrue().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return mapToDto(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllProducts();
        }
        return productRepository.searchProducts(query.trim()).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getProductsByCategory(String category) {
        return productRepository.findByCategoryIgnoreCaseAndActiveTrue(category).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getProductsByType(String type) {
        return productRepository.findByProductTypeIgnoreCaseAndActiveTrue(type).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getProductsByMerchant(Long merchantId) {
        return productRepository.findByMerchantId(merchantId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProductDto updateProduct(Long id, UpdateProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (request.getMerchantId() != null && !product.getMerchantId().equals(request.getMerchantId())) {
            throw new UnauthorizedException("Merchant is not authorized to edit another merchant's product");
        }

        product.setProductType(request.getProductType());
        product.setProductName(request.getProductName());
        product.setCategory(request.getCategory());
        product.setManufacturer(request.getManufacturer());
        product.setImage(request.getImage());
        product.setPrice(request.getPrice());
        product.setDescription(request.getDescription());
        if (request.getSpecification() != null) {
            product.setSpecification(request.getSpecification());
        }
        if (request.getStockQuantity() != null) {
            product.setStockQuantity(request.getStockQuantity());
        }
        if (request.getActive() != null) {
            product.setActive(request.getActive());
        }

        Product updated = productRepository.save(product);
        return mapToDto(updated);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id, Long requestingMerchantId, boolean isAdmin) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (!isAdmin && requestingMerchantId != null && !product.getMerchantId().equals(requestingMerchantId)) {
            throw new UnauthorizedException("Merchant is not authorized to delete another merchant's product");
        }

        product.setActive(false);
        productRepository.save(product);
    }

    @Override
    @Transactional
    public ProductDto deductStock(Long id, Integer quantity) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        int current = product.getStockQuantity() != null ? product.getStockQuantity() : 0;
        int qtyToDeduct = quantity != null ? quantity : 1;
        product.setStockQuantity(Math.max(0, current - qtyToDeduct));
        Product saved = productRepository.save(product);
        return mapToDto(saved);
    }

    @Override
    @Transactional
    public ProductDto updateStock(Long id, Integer newStock) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        product.setStockQuantity(newStock != null ? Math.max(0, newStock) : 0);
        Product saved = productRepository.save(product);
        return mapToDto(saved);
    }

    private ProductDto mapToDto(Product product) {
        return ProductDto.builder()
                .productId(product.getProductId())
                .productType(product.getProductType())
                .productName(product.getProductName())
                .category(product.getCategory())
                .rating(product.getRating())
                .numberOfRatings(product.getNumberOfRatings())
                .manufacturer(product.getManufacturer())
                .image(product.getImage())
                .price(product.getPrice())
                .description(product.getDescription())
                .specification(product.getSpecification())
                .merchantId(product.getMerchantId())
                .stockQuantity(product.getStockQuantity() != null ? product.getStockQuantity() : 0)
                .active(product.isActive())
                .build();
    }
}
