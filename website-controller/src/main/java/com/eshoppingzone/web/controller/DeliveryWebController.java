package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.OrderWebClient;
import com.eshoppingzone.web.dto.WebDtos.AuthResponseDto;
import com.eshoppingzone.web.dto.WebDtos.OrderDto;
import com.eshoppingzone.web.dto.WebDtos.OrderStatusUpdateDto;
import com.eshoppingzone.web.security.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/delivery")
public class DeliveryWebController {

    private final OrderWebClient orderWebClient;
    private final com.eshoppingzone.web.client.WalletWebClient walletWebClient;

    public DeliveryWebController(OrderWebClient orderWebClient, com.eshoppingzone.web.client.WalletWebClient walletWebClient) {
        this.orderWebClient = orderWebClient;
        this.walletWebClient = walletWebClient;
    }

    @GetMapping
    public String deliveryDashboard(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"DELIVERY_AGENT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        List<OrderDto> assignedOrders = orderWebClient.getOrdersByDeliveryAgent(user.getUserId());
        com.eshoppingzone.web.dto.WebDtos.WalletDto wallet = null;
        try {
            wallet = walletWebClient.getCustomerWallet(user.getUserId());
        } catch (Exception ignored) {}

        model.addAttribute("orders", assignedOrders);
        model.addAttribute("wallet", wallet);
        return "delivery";
    }

    @PostMapping("/orders/{orderId}/status")
    public String updateStatus(@PathVariable Long orderId,
                               @RequestParam String orderStatus,
                               HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"DELIVERY_AGENT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        OrderStatusUpdateDto updateDto = OrderStatusUpdateDto.builder()
                .orderStatus(orderStatus)
                .deliveryAgentId(user.getUserId())
                .build();

        orderWebClient.updateOrderStatus(orderId, updateDto);
        return "redirect:/delivery";
    }

    @PostMapping("/orders/{orderId}/accept")
    public String acceptDeliveryOrder(@PathVariable Long orderId, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"DELIVERY_AGENT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        orderWebClient.acceptDelivery(orderId, user.getUserId());
        return "redirect:/delivery";
    }

    @PostMapping("/orders/{orderId}/reject")
    public String rejectDeliveryOrder(@PathVariable Long orderId, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"DELIVERY_AGENT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        orderWebClient.rejectDelivery(orderId, user.getUserId());
        return "redirect:/delivery";
    }
}
