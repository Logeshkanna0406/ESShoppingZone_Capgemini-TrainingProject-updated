package com.eshoppingzone.cart.service;

import com.eshoppingzone.cart.dto.AddToCartRequest;
import com.eshoppingzone.cart.dto.CartDto;
import com.eshoppingzone.cart.dto.UpdateQuantityRequest;

public interface CartService {
    CartDto getCartByCustomerId(Long customerId);
    CartDto addItemToCart(Long customerId, AddToCartRequest request);
    CartDto updateItemQuantity(Long customerId, Long productId, UpdateQuantityRequest request);
    CartDto removeItemFromCart(Long customerId, Long productId);
    void clearCart(Long customerId);
}
