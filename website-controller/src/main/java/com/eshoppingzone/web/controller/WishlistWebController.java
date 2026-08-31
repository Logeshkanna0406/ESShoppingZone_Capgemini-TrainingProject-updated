package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.CartWebClient;
import com.eshoppingzone.web.client.ProductWebClient;
import com.eshoppingzone.web.client.WishlistWebClient;
import com.eshoppingzone.web.dto.AddToWishlistRequest;
import com.eshoppingzone.web.dto.ApiResponse;
import com.eshoppingzone.web.dto.WebDtos.*;
import com.eshoppingzone.web.dto.WishlistDto;
import com.eshoppingzone.web.dto.WishlistItemDto;
import com.eshoppingzone.web.security.UserSession;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/wishlist")
@RequiredArgsConstructor
public class WishlistWebController {

    private final WishlistWebClient wishlistWebClient;
    private final ProductWebClient productWebClient;
    private final CartWebClient cartWebClient;

    @GetMapping
    public String viewWishlist(HttpSession session, Model model) {
        UserSession user = (UserSession) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            ApiResponse<WishlistDto> response = wishlistWebClient.getWishlist(user.getUserId());
            WishlistDto wishlist = response != null && response.getData() != null ? response.getData() : new WishlistDto();

            if (wishlist.getItems() != null) {
                for (WishlistItemDto item : wishlist.getItems()) {
                    try {
                        ProductDto product = productWebClient.getProductById(item.getProductId());
                        if (product != null) {
                            item.setProductName(product.getProductName());
                            item.setProductCategory(product.getCategory());
                            item.setProductImage(product.getImage());
                            item.setProductPrice(product.getPrice());
                            item.setInStock(product.getStockQuantity() != null && product.getStockQuantity() > 0);
                        }
                    } catch (Exception ignored) {
                    }
                }
            }

            model.addAttribute("wishlist", wishlist);
        } catch (Exception e) {
            model.addAttribute("error", "Unable to load wishlist: " + e.getMessage());
        }

        return "wishlist";
    }

    @PostMapping("/add/{productId}")
    public String addToWishlist(
            @PathVariable Long productId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserSession user = (UserSession) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            wishlistWebClient.addToWishlist(user.getUserId(), new AddToWishlistRequest(productId));
            redirectAttributes.addFlashAttribute("successMessage", "Product added to your Wishlist!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to add to wishlist: " + e.getMessage());
        }

        return "redirect:/products/" + productId;
    }

    @PostMapping("/remove/{productId}")
    public String removeFromWishlist(
            @PathVariable Long productId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserSession user = (UserSession) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            wishlistWebClient.removeFromWishlist(user.getUserId(), productId);
            redirectAttributes.addFlashAttribute("successMessage", "Item removed from wishlist.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to remove item: " + e.getMessage());
        }

        return "redirect:/wishlist";
    }

    @PostMapping("/move-to-cart/{productId}")
    public String moveToCart(@PathVariable Long productId, HttpSession session, RedirectAttributes redirectAttributes) {
        UserSession user = (UserSession) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            // 1. Add to cart
            cartWebClient.addItem(user.getUserId(), new AddToCartRequestDto(productId, 1));
            // 2. Remove from wishlist
            wishlistWebClient.removeFromWishlist(user.getUserId(), productId);
            redirectAttributes.addFlashAttribute("successMessage", "Item moved to your Cart!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to move item to cart: " + e.getMessage());
        }

        return "redirect:/cart";
    }
}
