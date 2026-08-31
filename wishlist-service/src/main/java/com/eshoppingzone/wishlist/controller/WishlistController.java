package com.eshoppingzone.wishlist.controller;

import com.eshoppingzone.wishlist.dto.*;
import com.eshoppingzone.wishlist.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlists")
@RequiredArgsConstructor
@Tag(name = "Wishlist", description = "Customer Wishlist Management APIs")
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping("/{customerId}")
    @Operation(summary = "Get customer wishlist")
    public ResponseEntity<ApiResponse<WishlistDto>> getWishlist(@PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.ok(wishlistService.getCustomerWishlist(customerId)));
    }

    @PostMapping("/{customerId}/items")
    @Operation(summary = "Add item to wishlist")
    public ResponseEntity<ApiResponse<WishlistItemDto>> addToWishlist(
            @PathVariable Long customerId,
            @Valid @RequestBody AddToWishlistRequest request) {
        WishlistItemDto item = wishlistService.addToWishlist(customerId, request);
        return new ResponseEntity<>(ApiResponse.ok("Item added to wishlist", item), HttpStatus.CREATED);
    }

    @DeleteMapping("/{customerId}/items/{productId}")
    @Operation(summary = "Remove item from wishlist")
    public ResponseEntity<ApiResponse<Void>> removeFromWishlist(
            @PathVariable Long customerId,
            @PathVariable Long productId) {
        wishlistService.removeFromWishlist(customerId, productId);
        return ResponseEntity.ok(ApiResponse.ok("Item removed from wishlist", null));
    }

    @GetMapping("/{customerId}/check/{productId}")
    @Operation(summary = "Check if item is in wishlist")
    public ResponseEntity<ApiResponse<Boolean>> isInWishlist(
            @PathVariable Long customerId,
            @PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.ok(wishlistService.isInWishlist(customerId, productId)));
    }

    @DeleteMapping("/{customerId}/clear")
    @Operation(summary = "Clear customer wishlist")
    public ResponseEntity<ApiResponse<Void>> clearWishlist(@PathVariable Long customerId) {
        wishlistService.clearWishlist(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Wishlist cleared", null));
    }
}
