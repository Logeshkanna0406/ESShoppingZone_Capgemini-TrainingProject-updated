package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.OrderWebClient;
import com.eshoppingzone.web.dto.WebDtos.AuthResponseDto;
import com.eshoppingzone.web.dto.WebDtos.OrderDto;
import com.eshoppingzone.web.security.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderWebController {

    private final OrderWebClient orderWebClient;

    public OrderWebController(OrderWebClient orderWebClient) {
        this.orderWebClient = orderWebClient;
    }

    @GetMapping
    public String viewOrders(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        List<OrderDto> orders = orderWebClient.getOrdersByCustomerId(user.getUserId());
        model.addAttribute("orders", orders);
        return "orders";
    }

    @GetMapping("/{id}")
    public String viewOrderDetails(@PathVariable Long id,
                                   @RequestParam(name = "cancelled", required = false) String cancelled,
                                   HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        OrderDto order = orderWebClient.getOrderById(id);

        // Security check
        if (!user.getUserId().equals(order.getCustomerId()) &&
            !"ADMIN".equalsIgnoreCase(user.getRole()) &&
            !user.getUserId().equals(order.getDeliveryAgentId())) {
            return "redirect:/orders";
        }

        if (cancelled != null) {
            model.addAttribute("successMessage", "Order has been canceled and refund processed if applicable.");
        }

        model.addAttribute("order", order);
        return "order-details";
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        try {
            orderWebClient.cancelOrder(id, user.getUserId(), "ADMIN".equalsIgnoreCase(user.getRole()));
            return "redirect:/orders/" + id + "?cancelled=true";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Cancellation rejected: " + e.getMessage());
            OrderDto order = orderWebClient.getOrderById(id);
            model.addAttribute("order", order);
            return "order-details";
        }
    }
}
