package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.CartWebClient;
import com.eshoppingzone.web.dto.WebDtos.AddToCartRequestDto;
import com.eshoppingzone.web.dto.WebDtos.AuthResponseDto;
import com.eshoppingzone.web.dto.WebDtos.CartDto;
import com.eshoppingzone.web.dto.WebDtos.UpdateQuantityRequestDto;
import com.eshoppingzone.web.security.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cart")
public class CartWebController {

    private final CartWebClient cartWebClient;

    public CartWebController(CartWebClient cartWebClient) {
        this.cartWebClient = cartWebClient;
    }

    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        CartDto cart = cartWebClient.getCart(user.getUserId());
        model.addAttribute("cart", cart);
        return "cart";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") Integer quantity,
                            HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        cartWebClient.addItem(user.getUserId(), AddToCartRequestDto.builder()
                .productId(productId)
                .quantity(quantity)
                .build());

        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String updateQuantity(@RequestParam Long productId,
                                 @RequestParam Integer quantity,
                                 HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        cartWebClient.updateQuantity(user.getUserId(), productId, UpdateQuantityRequestDto.builder()
                .quantity(quantity)
                .build());

        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeItem(@RequestParam Long productId, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        cartWebClient.removeItem(user.getUserId(), productId);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearCart(HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        cartWebClient.clearCart(user.getUserId());
        return "redirect:/cart";
    }
}
