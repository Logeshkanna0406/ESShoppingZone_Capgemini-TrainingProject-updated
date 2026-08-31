package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.OrderWebClient;
import com.eshoppingzone.web.dto.InvoiceDto;
import com.eshoppingzone.web.security.UserSession;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class InvoiceWebController {

    private final OrderWebClient orderWebClient;

    @GetMapping("/{id}/invoice")
    public String viewInvoice(@PathVariable Long id, HttpSession session, Model model) {
        UserSession user = (UserSession) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        try {
            InvoiceDto invoice = orderWebClient.getInvoice(id);
            model.addAttribute("invoice", invoice);
        } catch (Exception e) {
            model.addAttribute("error", "Unable to load invoice for order #" + id + ": " + e.getMessage());
            return "redirect:/orders/" + id;
        }

        return "invoice";
    }
}
