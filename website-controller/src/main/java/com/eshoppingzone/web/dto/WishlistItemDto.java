package com.eshoppingzone.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WishlistItemDto {
    private Long id;
    private Long customerId;
    private Long productId;
    private LocalDateTime addedAt;

    // Populated by web controller
    private String productName;
    private String productCategory;
    private String productImage;
    private java.math.BigDecimal productPrice;
    private Boolean inStock;
}
