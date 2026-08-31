package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.ReturnWebClient;
import com.eshoppingzone.web.dto.ApiResponse;
import com.eshoppingzone.web.dto.CreateReturnRequest;
import com.eshoppingzone.web.dto.ReturnRequestDto;
import com.eshoppingzone.web.dto.UpdateReturnStatusRequest;
import com.eshoppingzone.web.security.UserSession;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/returns")
@RequiredArgsConstructor
public class ReturnWebController {

    private final ReturnWebClient returnWebClient;
    private final com.eshoppingzone.web.client.OrderWebClient orderWebClient;

    @GetMapping({"", "/request"})
    public String viewReturns(HttpSession session, Model model) {
        com.eshoppingzone.web.dto.WebDtos.AuthResponseDto user = com.eshoppingzone.web.security.CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        try {
            ApiResponse<List<ReturnRequestDto>> response = returnWebClient.getCustomerReturns(user.getUserId());
            model.addAttribute("returns", response != null && response.getData() != null ? response.getData() : List.of());
        } catch (Exception e) {
            model.addAttribute("error", "Unable to load return requests: " + e.getMessage());
        }

        return "returns";
    }

    @PostMapping({"/create", "/request"})
    public String createReturn(
            @RequestParam Long orderId,
            @RequestParam String reason,
            @RequestParam(required = false) String comments,
            @RequestParam(required = false) BigDecimal refundAmount,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        com.eshoppingzone.web.dto.WebDtos.AuthResponseDto user = com.eshoppingzone.web.security.CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        try {
            BigDecimal finalRefundAmount = refundAmount;
            if (finalRefundAmount == null) {
                try {
                    com.eshoppingzone.web.dto.WebDtos.OrderDto order = orderWebClient.getOrderById(orderId);
                    if (order != null && order.getTotalAmount() != null) {
                        finalRefundAmount = order.getTotalAmount();
                    }
                } catch (Exception ignored) {}
            }
            if (finalRefundAmount == null) {
                finalRefundAmount = BigDecimal.ZERO;
            }

            CreateReturnRequest request = CreateReturnRequest.builder()
                    .orderId(orderId)
                    .customerId(user.getUserId())
                    .reason(reason)
                    .comments(comments)
                    .refundAmount(finalRefundAmount)
                    .build();

            returnWebClient.createReturn(request);
            redirectAttributes.addFlashAttribute("successMessage", "Return request for Order #" + orderId + " submitted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Could not submit return request: " + e.getMessage());
        }

        return "redirect:/orders/" + orderId;
    }

    @PostMapping("/admin/{id}/status")
    public String updateReturnStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String adminNotes,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserSession user = (UserSession) session.getAttribute("user");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        try {
            UpdateReturnStatusRequest request = UpdateReturnStatusRequest.builder()
                    .status(status)
                    .adminNotes(adminNotes)
                    .build();

            returnWebClient.updateStatus(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Return request #" + id + " updated to " + status);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update return status: " + e.getMessage());
        }

        return "redirect:/admin";
    }
}
