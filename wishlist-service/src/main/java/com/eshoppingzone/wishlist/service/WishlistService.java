package com.eshoppingzone.wishlist.service;

import com.eshoppingzone.wishlist.dto.AddToWishlistRequest;
import com.eshoppingzone.wishlist.dto.WishlistDto;
import com.eshoppingzone.wishlist.dto.WishlistItemDto;

public interface WishlistService {
    WishlistItemDto addToWishlist(Long customerId, AddToWishlistRequest request);
    WishlistDto getCustomerWishlist(Long customerId);
    void removeFromWishlist(Long customerId, Long productId);
    boolean isInWishlist(Long customerId, Long productId);
    void clearWishlist(Long customerId);
}
