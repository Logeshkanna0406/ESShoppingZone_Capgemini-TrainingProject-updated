package com.eshoppingzone.cart.controller;

import com.eshoppingzone.cart.dto.AddToCartRequest;
import com.eshoppingzone.cart.dto.ApiResponse;
import com.eshoppingzone.cart.dto.CartDto;
import com.eshoppingzone.cart.dto.UpdateQuantityRequest;
import com.eshoppingzone.cart.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
@Tag(name = "Cart", description = "Shopping Cart Management Endpoints")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get current cart for customer")
    public ResponseEntity<CartDto> getCart(@PathVariable Long customerId) {
        return ResponseEntity.ok(cartService.getCartByCustomerId(customerId));
    }

    @PostMapping("/{customerId}/items")
    @Operation(summary = "Add item to customer cart")
    public ResponseEntity<CartDto> addItem(@PathVariable Long customerId, @Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.ok(cartService.addItemToCart(customerId, request));
    }

    @PutMapping("/{customerId}/items/{productId}")
    @Operation(summary = "Update quantity of a product in customer cart")
    public ResponseEntity<CartDto> updateQuantity(@PathVariable Long customerId,
                                                  @PathVariable Long productId,
                                                  @Valid @RequestBody UpdateQuantityRequest request) {
        return ResponseEntity.ok(cartService.updateItemQuantity(customerId, productId, request));
    }

    @DeleteMapping("/{customerId}/items/{productId}")
    @Operation(summary = "Remove product from customer cart")
    public ResponseEntity<CartDto> removeItem(@PathVariable Long customerId, @PathVariable Long productId) {
        return ResponseEntity.ok(cartService.removeItemFromCart(customerId, productId));
    }

    @DeleteMapping("/{customerId}/clear")
    @Operation(summary = "Clear all items from customer cart")
    public ResponseEntity<ApiResponse<Void>> clearCart(@PathVariable Long customerId) {
        cartService.clearCart(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Cart cleared successfully", null));
    }
}
