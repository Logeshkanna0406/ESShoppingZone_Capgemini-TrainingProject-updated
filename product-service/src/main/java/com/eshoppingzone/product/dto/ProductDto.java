package com.eshoppingzone.product.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDto {
    private Long productId;
    private String productType;
    private String productName;
    private String category;
    private Double rating;
    private Integer numberOfRatings;
    private String manufacturer;
    private String image;
    private BigDecimal price;
    private String description;
    private String specification;
    private Long merchantId;
    private Integer stockQuantity;
    private boolean active;
}
