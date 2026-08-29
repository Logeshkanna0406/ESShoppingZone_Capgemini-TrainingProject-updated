package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.NotificationWebClient;
import com.eshoppingzone.web.client.OrderWebClient;
import com.eshoppingzone.web.client.ProductWebClient;
import com.eshoppingzone.web.client.ProfileWebClient;
import com.eshoppingzone.web.dto.WebDtos.*;
import com.eshoppingzone.web.security.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminWebController {

    private final ProfileWebClient profileWebClient;
    private final ProductWebClient productWebClient;
    private final OrderWebClient orderWebClient;
    private final NotificationWebClient notificationWebClient;
    private final com.eshoppingzone.web.client.WalletWebClient walletWebClient;

    public AdminWebController(ProfileWebClient profileWebClient,
                              ProductWebClient productWebClient,
                              OrderWebClient orderWebClient,
                              NotificationWebClient notificationWebClient,
                              com.eshoppingzone.web.client.WalletWebClient walletWebClient) {
        this.profileWebClient = profileWebClient;
        this.productWebClient = productWebClient;
        this.orderWebClient = orderWebClient;
        this.notificationWebClient = notificationWebClient;
        this.walletWebClient = walletWebClient;
    }

    @GetMapping
    public String adminDashboard(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        List<ProfileDto> allUsers = profileWebClient.getAllUsersForAdmin();
        List<OrderDto> allOrders = orderWebClient.getAllOrdersForAdmin();
        List<ProductDto> allProducts = productWebClient.getAllProducts();
        List<ProfileDto> deliveryAgents = profileWebClient.getProfilesByRole("DELIVERY_AGENT");
        WalletDto adminWallet = null;
        List<StatementDto> adminStatements = List.of();
        try {
            adminWallet = walletWebClient.getCustomerWallet(user.getUserId());
            adminStatements = walletWebClient.getCustomerStatements(user.getUserId());
        } catch (Exception ignored) {}

        model.addAttribute("users", allUsers);
        model.addAttribute("orders", allOrders);
        model.addAttribute("products", allProducts);
        model.addAttribute("deliveryAgents", deliveryAgents);
        model.addAttribute("wallet", adminWallet);
        model.addAttribute("statements", adminStatements);

        return "admin";
    }

    @PostMapping("/users/{id}/toggle-active")
    public String toggleUserStatus(@PathVariable Long id, @RequestParam boolean active, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        profileWebClient.toggleUserActiveStatus(id, new UserStatusUpdateDto(active));
        return "redirect:/admin?tab=users";
    }

    @PostMapping("/orders/{orderId}/assign")
    public String assignDelivery(@PathVariable Long orderId, @RequestParam Long deliveryAgentId, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        orderWebClient.assignDeliveryAgent(orderId, deliveryAgentId);
        return "redirect:/admin?tab=orders";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProductByAdmin(@PathVariable Long id, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        productWebClient.deleteProduct(id, null, true);
        return "redirect:/admin?tab=products";
    }

    @PostMapping("/products/{id}/notify-stock")
    public String notifyMerchantLowStock(@PathVariable Long id,
                                         @RequestParam Long merchantId,
                                         @RequestParam String productName,
                                         @RequestParam Integer stock,
                                         HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        try {
            String message = "Admin Alert: Product '" + productName + "' (ID: " + id + ") has low inventory (" + stock + " items remaining). Please restock soon!";
            notificationWebClient.sendNotification(merchantId, "Low Stock Warning", message, "STOCK_ALERT");
        } catch (Exception ignored) {}

        return "redirect:/admin?tab=products&notified=true";
    }
}
