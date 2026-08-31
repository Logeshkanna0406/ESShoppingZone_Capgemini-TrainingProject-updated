package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.ReviewWebClient;
import com.eshoppingzone.web.dto.CreateReviewRequest;
import com.eshoppingzone.web.dto.ReplyReviewRequest;
import com.eshoppingzone.web.security.UserSession;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewWebController {

    private final ReviewWebClient reviewWebClient;

    @PostMapping("/add")
    public String addReview(
            @RequestParam Long productId,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) String productTitle,
            @RequestParam Integer rating,
            @RequestParam String comment,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        com.eshoppingzone.web.dto.WebDtos.AuthResponseDto user = com.eshoppingzone.web.security.CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        try {
            CreateReviewRequest request = new CreateReviewRequest();
            request.setProductId(productId);
            request.setMerchantId(merchantId);
            request.setProductTitle(productTitle);
            request.setCustomerId(user.getUserId());
            request.setCustomerName(user.getFullName() != null ? user.getFullName() : user.getUsername());
            request.setRating(rating);
            request.setComment(comment);

            reviewWebClient.addReview(request);
            redirectAttributes.addFlashAttribute("successMessage", "Thank you! Your review has been submitted.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Could not submit review: " + e.getMessage());
        }

        return "redirect:/products/" + productId;
    }

    @PostMapping("/{reviewId}/reply")
    public String replyToReview(
            @PathVariable Long reviewId,
            @RequestParam(required = false) Long productId,
            @RequestParam String merchantReply,
            @RequestParam(required = false, defaultValue = "product") String source,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        com.eshoppingzone.web.dto.WebDtos.AuthResponseDto user = com.eshoppingzone.web.security.CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        try {
            ReplyReviewRequest request = new ReplyReviewRequest();
            request.setMerchantReply(merchantReply);
            reviewWebClient.replyToReview(reviewId, request);
            redirectAttributes.addFlashAttribute("successMessage", "Merchant reply posted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Could not post reply: " + e.getMessage());
        }

        if ("merchant".equalsIgnoreCase(source)) {
            return "redirect:/merchant";
        }

        return productId != null ? "redirect:/products/" + productId : "redirect:/merchant";
    }

    @PostMapping("/{reviewId}/delete")
    public String deleteReview(
            @PathVariable Long reviewId,
            @RequestParam Long productId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserSession user = (UserSession) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            reviewWebClient.deleteReview(reviewId);
            redirectAttributes.addFlashAttribute("successMessage", "Review deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete review: " + e.getMessage());
        }

        return "redirect:/products/" + productId;
    }
}
