package com.eshoppingzone.notification.controller;

import com.eshoppingzone.notification.dto.ApiResponse;
import com.eshoppingzone.notification.dto.NotificationDto;
import com.eshoppingzone.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "User Notification Center Endpoints")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all notifications for a specific customer")
    public ResponseEntity<List<NotificationDto>> getNotificationsByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(notificationService.getNotificationsByCustomerId(customerId));
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "Mark a notification as read")
    public ResponseEntity<NotificationDto> markAsRead(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.markAsRead(id));
    }

    @PutMapping("/customer/{customerId}/read-all")
    @Operation(summary = "Mark all unread notifications for a customer as read")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(@PathVariable Long customerId) {
        notificationService.markAllAsRead(customerId);
        return ResponseEntity.ok(ApiResponse.ok("All notifications marked as read", null));
    }

    @PostMapping("/send")
    @Operation(summary = "Send a direct notification or alert to a user or merchant")
    public ResponseEntity<NotificationDto> sendNotification(@RequestParam Long recipientId,
                                                            @RequestParam(required = false) String title,
                                                            @RequestParam String message,
                                                            @RequestParam(defaultValue = "ALERT") String type) {
        return ResponseEntity.ok(notificationService.sendDirectNotification(recipientId, title, message, type));
    }
}
