package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.CartWebClient;
import com.eshoppingzone.web.client.NotificationWebClient;
import com.eshoppingzone.web.dto.WebDtos.AuthResponseDto;
import com.eshoppingzone.web.dto.WebDtos.CartDto;
import com.eshoppingzone.web.dto.WebDtos.NotificationDto;
import com.eshoppingzone.web.security.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
public class GlobalWebControllerAdvice {

    private final CartWebClient cartWebClient;
    private final NotificationWebClient notificationWebClient;

    public GlobalWebControllerAdvice(CartWebClient cartWebClient, NotificationWebClient notificationWebClient) {
        this.cartWebClient = cartWebClient;
        this.notificationWebClient = notificationWebClient;
    }

    @ModelAttribute
    public void addGlobalAttributes(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        model.addAttribute("currentUser", user);

        int cartCount = 0;
        int unreadNotificationsCount = 0;

        if (user != null && "CUSTOMER".equalsIgnoreCase(user.getRole())) {
            try {
                CartDto cart = cartWebClient.getCart(user.getUserId());
                if (cart != null) {
                    cartCount = cart.getTotalItemCount();
                }
            } catch (Exception ignored) {
            }

            try {
                List<NotificationDto> notifications = notificationWebClient.getNotifications(user.getUserId());
                if (notifications != null) {
                    unreadNotificationsCount = (int) notifications.stream().filter(n -> !n.isRead()).count();
                }
            } catch (Exception ignored) {
            }
        }

        model.addAttribute("cartCount", cartCount);
        model.addAttribute("unreadNotificationsCount", unreadNotificationsCount);
    }

    @ExceptionHandler(Exception.class)
    public String handleException(Exception ex, Model model) {
        model.addAttribute("errorMessage", ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred");
        return "error";
    }
}
