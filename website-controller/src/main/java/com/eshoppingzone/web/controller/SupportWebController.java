package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.ProfileWebClient;
import com.eshoppingzone.web.dto.ApiResponse;
import com.eshoppingzone.web.dto.CreateTicketRequest;
import com.eshoppingzone.web.dto.ReplyTicketRequest;
import com.eshoppingzone.web.dto.SupportTicketDto;
import com.eshoppingzone.web.security.UserSession;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/support")
@RequiredArgsConstructor
public class SupportWebController {

    private final ProfileWebClient profileWebClient;

    @GetMapping
    public String viewSupport(HttpSession session, Model model) {
        UserSession user = (UserSession) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            ApiResponse<List<SupportTicketDto>> response = profileWebClient.getCustomerSupportTickets(user.getUserId());
            model.addAttribute("tickets", response != null && response.getData() != null ? response.getData() : List.of());
        } catch (Exception e) {
            model.addAttribute("error", "Unable to load support tickets: " + e.getMessage());
        }

        return "support";
    }

    @PostMapping("/create")
    public String createTicket(
            @RequestParam String subject,
            @RequestParam String message,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserSession user = (UserSession) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            CreateTicketRequest request = new CreateTicketRequest();
            request.setCustomerId(user.getUserId());
            request.setCustomerEmail(user.getEmail());
            request.setSubject(subject);
            request.setMessage(message);

            profileWebClient.createSupportTicket(request);
            redirectAttributes.addFlashAttribute("successMessage", "Your query has been submitted! Support will respond shortly.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to submit ticket: " + e.getMessage());
        }

        return "redirect:/support";
    }

    @PostMapping("/admin/{id}/reply")
    public String replyTicket(
            @PathVariable Long id,
            @RequestParam String adminResponse,
            @RequestParam(defaultValue = "RESOLVED") String status,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UserSession user = (UserSession) session.getAttribute("user");
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        try {
            ReplyTicketRequest request = new ReplyTicketRequest();
            request.setAdminResponse(adminResponse);
            request.setStatus(status);

            profileWebClient.replySupportTicket(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Support ticket #" + id + " updated successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to reply to ticket: " + e.getMessage());
        }

        return "redirect:/admin";
    }
}
