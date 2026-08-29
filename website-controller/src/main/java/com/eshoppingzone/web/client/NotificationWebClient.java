package com.eshoppingzone.web.client;

import com.eshoppingzone.web.dto.WebDtos.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "notification-service-client", url = "${services.notification-service.url:http://localhost:8086}")
public interface NotificationWebClient {

    @GetMapping("/api/notifications/customer/{customerId}")
    List<NotificationDto> getNotifications(@PathVariable("customerId") Long customerId);

    @PutMapping("/api/notifications/{id}/read")
    NotificationDto markAsRead(@PathVariable("id") Long id);

    @PutMapping("/api/notifications/customer/{customerId}/read-all")
    void markAllAsRead(@PathVariable("customerId") Long customerId);

    @PostMapping("/api/notifications/send")
    NotificationDto sendNotification(@RequestParam("recipientId") Long recipientId,
                                     @RequestParam(value = "title", required = false) String title,
                                     @RequestParam("message") String message,
                                     @RequestParam(value = "type", defaultValue = "ALERT") String type);
}
