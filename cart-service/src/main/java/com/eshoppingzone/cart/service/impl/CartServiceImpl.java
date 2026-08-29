package com.eshoppingzone.cart.service.impl;

import com.eshoppingzone.cart.client.ProductServiceClient;
import com.eshoppingzone.cart.dto.*;
import com.eshoppingzone.cart.entity.Cart;
import com.eshoppingzone.cart.entity.CartItem;
import com.eshoppingzone.cart.exception.InvalidRequestException;
import com.eshoppingzone.cart.exception.ResourceNotFoundException;
import com.eshoppingzone.cart.exception.ServiceUnavailableException;
import com.eshoppingzone.cart.repository.CartItemRepository;
import com.eshoppingzone.cart.repository.CartRepository;
import com.eshoppingzone.cart.service.CartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductServiceClient productServiceClient;

    public CartServiceImpl(CartRepository cartRepository,
                           CartItemRepository cartItemRepository,
                           ProductServiceClient productServiceClient) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productServiceClient = productServiceClient;
    }

    @Override
    @Transactional
    public CartDto getCartByCustomerId(Long customerId) {
        Cart cart = getOrCreateCart(customerId);
        return mapToDto(cart);
    }

    @Override
    @Transactional
    public CartDto addItemToCart(Long customerId, AddToCartRequest request) {
        ProductResponseDto product;
        try {
            product = productServiceClient.getProductById(request.getProductId());
        } catch (Exception e) {
            throw new ServiceUnavailableException("Unable to contact Product Service or product not found");
        }

        if (product == null || !product.isActive()) {
            throw new InvalidRequestException("Product is unavailable or inactive");
        }

        int availableStock = product.getStockQuantity() != null ? product.getStockQuantity() : 0;
        if (availableStock <= 0) {
            throw new InvalidRequestException("Product is out of stock");
        }

        Cart cart = getOrCreateCart(customerId);

        Optional<CartItem> existingItemOpt = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(request.getProductId()))
                .findFirst();

        int requestedQty = request.getQuantity() != null && request.getQuantity() > 0 ? request.getQuantity() : 1;

        if (existingItemOpt.isPresent()) {
            CartItem existingItem = existingItemOpt.get();
            int newTotal = existingItem.getQuantity() + requestedQty;
            // Cap at available stock
            if (newTotal > availableStock) {
                newTotal = availableStock;
            }
            existingItem.setQuantity(newTotal);
            existingItem.setStockQuantity(availableStock);
            existingItem.setPrice(product.getPrice()); // Always update to authoritative current price
            existingItem.recalculateSubtotal();
        } else {
            int finalQty = Math.min(requestedQty, availableStock);
            CartItem newItem = CartItem.builder()
                    .productId(product.getProductId())
                    .productName(product.getProductName())
                    .image(product.getImage())
                    .price(product.getPrice())
                    .merchantId(product.getMerchantId())
                    .quantity(finalQty)
                    .stockQuantity(availableStock)
                    .subtotal(product.getPrice().multiply(BigDecimal.valueOf(finalQty)))
                    .cart(cart)
                    .build();
            cart.getItems().add(newItem);
        }

        cart.recalculateTotal();
        Cart saved = cartRepository.save(cart);
        return mapToDto(saved);
    }

    @Override
    @Transactional
    public CartDto updateItemQuantity(Long customerId, Long productId, UpdateQuantityRequest request) {
        Cart cart = getOrCreateCart(customerId);

        Optional<CartItem> itemOpt = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst();

        if (itemOpt.isEmpty()) {
            throw new ResourceNotFoundException("Product not found in cart");
        }

        CartItem item = itemOpt.get();
        if (request.getQuantity() <= 0) {
            cart.getItems().remove(item);
            cartItemRepository.delete(item);
        } else {
            // Check available stock from product service
            int availableStock = 9999;
            try {
                ProductResponseDto product = productServiceClient.getProductById(productId);
                if (product != null && product.getStockQuantity() != null) {
                    availableStock = product.getStockQuantity();
                }
            } catch (Exception ignored) {}

            int finalQty = request.getQuantity();
            if (finalQty > availableStock) {
                finalQty = Math.max(1, availableStock);
            }
            item.setQuantity(finalQty);
            item.setStockQuantity(availableStock);
            item.recalculateSubtotal();
        }

        cart.recalculateTotal();
        Cart saved = cartRepository.save(cart);
        return mapToDto(saved);
    }

    @Override
    @Transactional
    public CartDto removeItemFromCart(Long customerId, Long productId) {
        Cart cart = getOrCreateCart(customerId);

        Optional<CartItem> itemOpt = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst();

        if (itemOpt.isPresent()) {
            CartItem item = itemOpt.get();
            cart.getItems().remove(item);
            cartItemRepository.delete(item);
            cart.recalculateTotal();
            cart = cartRepository.save(cart);
        }

        return mapToDto(cart);
    }

    @Override
    @Transactional
    public void clearCart(Long customerId) {
        Cart cart = cartRepository.findByCustomerId(customerId).orElse(null);
        if (cart != null) {
            cart.getItems().clear();
            cart.setTotalPrice(BigDecimal.ZERO);
            cartRepository.save(cart);
        }
    }

    private Cart getOrCreateCart(Long customerId) {
        return cartRepository.findByCustomerId(customerId)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .customerId(customerId)
                            .items(new ArrayList<>())
                            .totalPrice(BigDecimal.ZERO)
                            .build();
                    return cartRepository.save(newCart);
                });
    }

    private CartDto mapToDto(Cart cart) {
        List<CartItemDto> itemDtos = cart.getItems() != null ?
                cart.getItems().stream().map(this::mapToItemDto).collect(Collectors.toList()) :
                new ArrayList<>();

        int totalCount = itemDtos.stream().mapToInt(CartItemDto::getQuantity).sum();

        return CartDto.builder()
                .cartId(cart.getCartId())
                .customerId(cart.getCustomerId())
                .items(itemDtos)
                .totalPrice(cart.getTotalPrice() != null ? cart.getTotalPrice() : BigDecimal.ZERO)
                .totalItemCount(totalCount)
                .build();
    }

    private CartItemDto mapToItemDto(CartItem item) {
        return CartItemDto.builder()
                .cartItemId(item.getCartItemId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .image(item.getImage())
                .price(item.getPrice())
                .merchantId(item.getMerchantId())
                .quantity(item.getQuantity())
                .stockQuantity(item.getStockQuantity())
                .subtotal(item.getSubtotal())
                .build();
    }
}
