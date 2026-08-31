package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.CouponWebClient;
import com.eshoppingzone.web.dto.ApiResponse;
import com.eshoppingzone.web.dto.CouponDto;
import com.eshoppingzone.web.dto.CouponValidationResponse;
import com.eshoppingzone.web.dto.CreateCouponRequest;
import com.eshoppingzone.web.security.UserSession;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/coupons")
@RequiredArgsConstructor
public class CouponWebController {

    private final CouponWebClient couponWebClient;

    @GetMapping
    public String couponsPage(org.springframework.ui.Model model) {
        java.util.List<CouponDto> coupons = java.util.List.of();
        try {
            ApiResponse<java.util.List<CouponDto>> resp = couponWebClient.getActiveCoupons();
            if (resp != null && resp.getData() != null) {
                coupons = resp.getData();
            }
        } catch (Exception ignored) {}
        model.addAttribute("coupons", coupons);
        return "coupons";
    }

    @GetMapping("/validate")
    @ResponseBody
    public ResponseEntity<CouponValidationResponse> validateCoupon(
            @RequestParam String code,
            @RequestParam BigDecimal amount) {
        try {
            ApiResponse<CouponValidationResponse> response = couponWebClient.validateCoupon(code, amount);
            if (response != null && response.getData() != null) {
                return ResponseEntity.ok(response.getData());
            }
            return ResponseEntity.ok(CouponValidationResponse.builder().valid(false).message("Invalid coupon code").build());
        } catch (Exception e) {
            return ResponseEntity.ok(CouponValidationResponse.builder().valid(false).message("Coupon validation failed: " + e.getMessage()).build());
        }
    }

    @PostMapping("/admin/create")
    public String createCoupon(
            @ModelAttribute CreateCouponRequest request,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        com.eshoppingzone.web.dto.WebDtos.AuthResponseDto user = com.eshoppingzone.web.security.CurrentUser.get(session);
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        try {
            couponWebClient.createCoupon(request);
            redirectAttributes.addFlashAttribute("successMessage", "Coupon '" + request.getCode() + "' created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create coupon: " + e.getMessage());
        }

        return "redirect:/admin?tab=coupons";
    }

    @PostMapping("/admin/{id}/toggle")
    public String toggleCouponStatus(
            @PathVariable Long id,
            @RequestParam boolean active,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        com.eshoppingzone.web.dto.WebDtos.AuthResponseDto user = com.eshoppingzone.web.security.CurrentUser.get(session);
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        try {
            couponWebClient.toggleStatus(id, active);
            redirectAttributes.addFlashAttribute("successMessage", "Coupon status updated");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update coupon status: " + e.getMessage());
        }

        return "redirect:/admin?tab=coupons";
    }

    @PostMapping("/admin/{id}/delete")
    public String deleteCoupon(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        com.eshoppingzone.web.dto.WebDtos.AuthResponseDto user = com.eshoppingzone.web.security.CurrentUser.get(session);
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        try {
            couponWebClient.deleteCoupon(id);
            redirectAttributes.addFlashAttribute("successMessage", "Coupon deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete coupon: " + e.getMessage());
        }

        return "redirect:/admin?tab=coupons";
    }
}
