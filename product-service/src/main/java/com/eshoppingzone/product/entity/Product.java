package com.eshoppingzone.product.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    @Column(nullable = false, length = 50)
    private String productType;

    @Column(nullable = false, length = 150)
    private String productName;

    @Column(nullable = false, length = 50)
    private String category;

    @Builder.Default
    @Column(nullable = false)
    private Double rating = 4.5;

    @Builder.Default
    @Column(nullable = false)
    private Integer numberOfRatings = 10;

    @Column(nullable = false, length = 100)
    private String manufacturer;

    @Column(nullable = false, length = 500)
    private String image;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(length = 2000)
    private String specification;

    @Column(nullable = false)
    private Long merchantId;

    @Builder.Default
    @Column(nullable = false)
    private Integer stockQuantity = 0;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;
}
