package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.OrderWebClient;
import com.eshoppingzone.web.client.ProductWebClient;
import com.eshoppingzone.web.client.ReviewWebClient;
import com.eshoppingzone.web.client.WalletWebClient;
import com.eshoppingzone.web.dto.WebDtos.*;
import com.eshoppingzone.web.security.CurrentUser;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/merchant")
@RequiredArgsConstructor
public class MerchantWebController {

    private final ProductWebClient productWebClient;
    private final WalletWebClient walletWebClient;
    private final OrderWebClient orderWebClient;
    private final ReviewWebClient reviewWebClient;
    private final com.eshoppingzone.web.client.ReturnWebClient returnWebClient;

    @GetMapping
    public String merchantDashboard(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        List<ProductDto> products = productWebClient.getProductsByMerchant(user.getUserId());
        WalletDto wallet = null;
        try {
            wallet = walletWebClient.getMerchantWallet(user.getUserId());
        } catch (Exception ignored) {}
        List<StatementDto> statements = null;
        try {
            statements = walletWebClient.getMerchantStatements(user.getUserId());
        } catch (Exception ignored) {}

        List<OrderDto> merchantOrders = null;
        try {
            merchantOrders = orderWebClient.getOrdersByMerchant(user.getUserId());
        } catch (Exception ignored) {}

        List<com.eshoppingzone.web.dto.ReturnRequestDto> returnRequests = List.of();
        try {
            com.eshoppingzone.web.dto.ApiResponse<List<com.eshoppingzone.web.dto.ReturnRequestDto>> retResp = returnWebClient.getAllReturns();
            if (retResp != null && retResp.getData() != null) {
                returnRequests = retResp.getData();
            }
        } catch (Exception ignored) {}

        List<com.eshoppingzone.web.dto.ReviewDto> reviews = List.of();
        try {
            com.eshoppingzone.web.dto.ApiResponse<List<com.eshoppingzone.web.dto.ReviewDto>> revResp = reviewWebClient.getReviewsByMerchant(user.getUserId());
            if (revResp != null && revResp.getData() != null) {
                reviews = revResp.getData();
            }
        } catch (Exception ignored) {}

        model.addAttribute("products", products != null ? products : List.of());
        model.addAttribute("wallet", wallet);
        model.addAttribute("statements", statements != null ? statements : List.of());
        model.addAttribute("orders", merchantOrders != null ? merchantOrders : List.of());
        model.addAttribute("returns", returnRequests);
        model.addAttribute("reviews", reviews);
        model.addAttribute("newProduct", new CreateProductRequestDto());
        model.addAttribute("withdrawRequest", new WithdrawRequestDto());

        return "merchant";
    }

    @PostMapping("/products/add")
    public String addProduct(@ModelAttribute CreateProductRequestDto request, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        request.setMerchantId(user.getUserId());
        productWebClient.addProduct(request);
        return "redirect:/merchant?tab=products";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        productWebClient.deleteProduct(id, user.getUserId(), false);
        return "redirect:/merchant?tab=products";
    }

    @PostMapping("/products/{id}/stock")
    public String updateStock(@PathVariable Long id, @RequestParam Integer stock, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        productWebClient.updateStock(id, stock);
        return "redirect:/merchant?tab=products";
    }

    @GetMapping("/wallet")
    public String merchantWallet(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        WalletDto wallet = walletWebClient.getMerchantWallet(user.getUserId());
        List<StatementDto> statements = walletWebClient.getMerchantStatements(user.getUserId());

        model.addAttribute("wallet", wallet);
        model.addAttribute("statements", statements);
        model.addAttribute("withdrawRequest", new WithdrawRequestDto());

        return "merchant";
    }

    @PostMapping("/wallet/withdraw")
    public String withdraw(@ModelAttribute WithdrawRequestDto request, HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        try {
            walletWebClient.withdrawMerchantMoney(user.getUserId(), request);
            return "redirect:/merchant?withdraw=success";
        } catch (Exception e) {
            model.addAttribute("error", "Withdrawal failed: " + e.getMessage());
            return merchantWallet(session, model);
        }
    }

    @PostMapping("/returns/{id}/status")
    public String updateReturnStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String merchantNotes,
            HttpSession session,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

        AuthResponseDto user = CurrentUser.get(session);
        if (user == null || !"MERCHANT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        try {
            com.eshoppingzone.web.dto.UpdateReturnStatusRequest request = com.eshoppingzone.web.dto.UpdateReturnStatusRequest.builder()
                    .status(status)
                    .adminNotes(merchantNotes != null && !merchantNotes.isEmpty() ? "Merchant Note: " + merchantNotes : "Processed by Merchant")
                    .build();

            returnWebClient.updateStatus(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Return request #" + id + " has been " + status.toLowerCase() + " successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update return status: " + e.getMessage());
        }

        return "redirect:/merchant";
    }
}
