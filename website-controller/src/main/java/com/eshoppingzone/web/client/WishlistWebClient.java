package com.eshoppingzone.web.client;

import com.eshoppingzone.web.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "wishlist-service", url = "${services.wishlist-service.url:http://localhost:8088}")
public interface WishlistWebClient {

    @GetMapping("/api/wishlists/{customerId}")
    ApiResponse<WishlistDto> getWishlist(@PathVariable("customerId") Long customerId);

    @PostMapping("/api/wishlists/{customerId}/items")
    ApiResponse<WishlistItemDto> addToWishlist(@PathVariable("customerId") Long customerId, @RequestBody AddToWishlistRequest request);

    @DeleteMapping("/api/wishlists/{customerId}/items/{productId}")
    ApiResponse<Void> removeFromWishlist(@PathVariable("customerId") Long customerId, @PathVariable("productId") Long productId);

    @GetMapping("/api/wishlists/{customerId}/check/{productId}")
    ApiResponse<Boolean> isInWishlist(@PathVariable("customerId") Long customerId, @PathVariable("productId") Long productId);

    @DeleteMapping("/api/wishlists/{customerId}/clear")
    ApiResponse<Void> clearWishlist(@PathVariable("customerId") Long customerId);
}
