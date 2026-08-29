package com.eshoppingzone.web.controller;

import com.eshoppingzone.web.client.NotificationWebClient;
import com.eshoppingzone.web.dto.WebDtos.AuthResponseDto;
import com.eshoppingzone.web.dto.WebDtos.NotificationDto;
import com.eshoppingzone.web.security.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/notifications")
public class NotificationWebController {

    private final NotificationWebClient notificationWebClient;

    public NotificationWebController(NotificationWebClient notificationWebClient) {
        this.notificationWebClient = notificationWebClient;
    }

    @GetMapping
    public String viewNotifications(HttpSession session, Model model) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        List<NotificationDto> notifications = notificationWebClient.getNotifications(user.getUserId());
        model.addAttribute("notifications", notifications);
        return "notifications";
    }

    @PostMapping("/{id}/read")
    public String markRead(@PathVariable Long id, HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        notificationWebClient.markAsRead(id);
        return "redirect:/notifications";
    }

    @PostMapping("/read-all")
    public String markAllRead(HttpSession session) {
        AuthResponseDto user = CurrentUser.get(session);
        if (user == null) {
            return "redirect:/login";
        }

        notificationWebClient.markAllAsRead(user.getUserId());
        return "redirect:/notifications";
    }
}
