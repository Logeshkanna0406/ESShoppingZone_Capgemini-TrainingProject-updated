package com.eshoppingzone.wishlist.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddToWishlistRequest {
    @NotNull(message = "Product ID is required")
    private Long productId;
}
