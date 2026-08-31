package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.*;
import com.eshoppingzone.web.dto.*;
import com.eshoppingzone.web.dto.WebDtos.*;
import com.eshoppingzone.web.security.CurrentUser;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminWebController {

    private final ProfileWebClient profileWebClient;
    private final ProductWebClient productWebClient;
    private final OrderWebClient orderWebClient;
    private final NotificationWebClient notificationWebClient;
    private final WalletWebClient walletWebClient;
    private final CouponWebClient couponWebClient;
    private final ReturnWebClient returnWebClient;
    private final AnalyticsWebClient analyticsWebClient;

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

        // Analytics
        AnalyticsSummaryDto analytics = null;
        try {
            ApiResponse<AnalyticsSummaryDto> aResp = analyticsWebClient.getSummary();
            if (aResp != null) analytics = aResp.getData();
        } catch (Exception ignored) {}

        // Categories
        List<CategoryDto> categories = List.of();
        try {
            ApiResponse<List<CategoryDto>> catResp = productWebClient.getAllCategories();
            if (catResp != null && catResp.getData() != null) categories = catResp.getData();
        } catch (Exception ignored) {}

        // Coupons
        List<CouponDto> coupons = List.of();
        try {
            ApiResponse<List<CouponDto>> coupResp = couponWebClient.getAllCoupons();
            if (coupResp != null && coupResp.getData() != null) coupons = coupResp.getData();
        } catch (Exception ignored) {}

        // Returns
        List<ReturnRequestDto> returns = List.of();
        try {
            ApiResponse<List<ReturnRequestDto>> retResp = returnWebClient.getAllReturns();
            if (retResp != null && retResp.getData() != null) returns = retResp.getData();
        } catch (Exception ignored) {}

        // Support tickets
        List<SupportTicketDto> supportTickets = List.of();
        try {
            ApiResponse<List<SupportTicketDto>> stResp = profileWebClient.getAllSupportTickets();
            if (stResp != null && stResp.getData() != null) supportTickets = stResp.getData();
        } catch (Exception ignored) {}

        model.addAttribute("users", allUsers != null ? allUsers : List.of());
        model.addAttribute("orders", allOrders != null ? allOrders : List.of());
        model.addAttribute("products", allProducts != null ? allProducts : List.of());
        model.addAttribute("deliveryAgents", deliveryAgents != null ? deliveryAgents : List.of());
        model.addAttribute("wallet", adminWallet);
        model.addAttribute("statements", adminStatements);
        model.addAttribute("analytics", analytics);
        model.addAttribute("categories", categories);
        model.addAttribute("coupons", coupons);
        model.addAttribute("returns", returns);
        model.addAttribute("supportTickets", supportTickets);
        model.addAttribute("newCategory", new CreateCategoryRequest());
        model.addAttribute("newCoupon", new CreateCouponRequest());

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

    @PostMapping("/merchants/{id}/approval")
    public String updateMerchantApproval(
            @PathVariable Long id,
            @RequestParam String status,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        try {
            profileWebClient.updateApproval(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Merchant status updated to " + status);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update status: " + e.getMessage());
        }

        return "redirect:/admin?tab=users";
    }

    @PostMapping("/categories/add")
    public String addCategory(
            @ModelAttribute CreateCategoryRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        try {
            productWebClient.createCategory(request);
            redirectAttributes.addFlashAttribute("successMessage", "Category added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to add category: " + e.getMessage());
        }

        return "redirect:/admin?tab=categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        try {
            productWebClient.deleteCategory(id);
            redirectAttributes.addFlashAttribute("successMessage", "Category deleted");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete category: " + e.getMessage());
        }

        return "redirect:/admin?tab=categories";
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
