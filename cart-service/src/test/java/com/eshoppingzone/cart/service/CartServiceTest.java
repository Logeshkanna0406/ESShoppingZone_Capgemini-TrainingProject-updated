package com.eshoppingzone.cart.service;

import com.eshoppingzone.cart.client.ProductServiceClient;
import com.eshoppingzone.cart.dto.AddToCartRequest;
import com.eshoppingzone.cart.dto.CartDto;
import com.eshoppingzone.cart.dto.ProductResponseDto;
import com.eshoppingzone.cart.dto.UpdateQuantityRequest;
import com.eshoppingzone.cart.entity.Cart;
import com.eshoppingzone.cart.entity.CartItem;
import com.eshoppingzone.cart.repository.CartItemRepository;
import com.eshoppingzone.cart.repository.CartRepository;
import com.eshoppingzone.cart.service.impl.CartServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductServiceClient productServiceClient;

    @InjectMocks
    private CartServiceImpl cartService;

    private Cart sampleCart;
    private ProductResponseDto sampleProduct;

    @BeforeEach
    void setUp() {
        sampleCart = Cart.builder()
                .cartId(1L)
                .customerId(10L)
                .items(new ArrayList<>())
                .totalPrice(BigDecimal.ZERO)
                .build();

        sampleProduct = ProductResponseDto.builder()
                .productId(101L)
                .productName("Flagship Phone")
                .price(new BigDecimal("1000.00"))
                .merchantId(3L)
                .stockQuantity(50)
                .active(true)
                .build();
    }

    @Test
    @DisplayName("Add Item To Cart - Calculates Authoritative Subtotal and Total")
    void addItemToCart_CalculatesCorrectTotals() {
        when(productServiceClient.getProductById(101L)).thenReturn(sampleProduct);
        when(cartRepository.findByCustomerId(10L)).thenReturn(Optional.of(sampleCart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AddToCartRequest req = AddToCartRequest.builder().productId(101L).quantity(2).build();
        CartDto result = cartService.addItemToCart(10L, req);

        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertEquals(new BigDecimal("2000.00"), result.getTotalPrice());
        assertEquals(2, result.getTotalItemCount());
    }

    @Test
    @DisplayName("Update Item Quantity - Updates Subtotal and Total")
    void updateItemQuantity_UpdatesTotals() {
        CartItem item = CartItem.builder()
                .cartItemId(1L)
                .productId(101L)
                .productName("Flagship Phone")
                .price(new BigDecimal("1000.00"))
                .merchantId(3L)
                .quantity(2)
                .subtotal(new BigDecimal("2000.00"))
                .cart(sampleCart)
                .build();
        sampleCart.getItems().add(item);
        sampleCart.setTotalPrice(new BigDecimal("2000.00"));

        when(cartRepository.findByCustomerId(10L)).thenReturn(Optional.of(sampleCart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateQuantityRequest updateReq = UpdateQuantityRequest.builder().quantity(5).build();
        CartDto result = cartService.updateItemQuantity(10L, 101L, updateReq);

        assertNotNull(result);
        assertEquals(new BigDecimal("5000.00"), result.getTotalPrice());
        assertEquals(5, result.getTotalItemCount());
    }

    @Test
    @DisplayName("Clear Cart - Resets Items and Total to Zero")
    void clearCart_ResetsCart() {
        when(cartRepository.findByCustomerId(10L)).thenReturn(Optional.of(sampleCart));

        assertDoesNotThrow(() -> cartService.clearCart(10L));
        assertEquals(BigDecimal.ZERO, sampleCart.getTotalPrice());
        assertTrue(sampleCart.getItems().isEmpty());
    }
}
