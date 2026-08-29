package com.eshoppingzone.notification.service;

import com.eshoppingzone.notification.dto.EventPayloadDto;
import com.eshoppingzone.notification.dto.NotificationDto;
import com.eshoppingzone.notification.entity.Notification;
import com.eshoppingzone.notification.repository.NotificationRepository;
import com.eshoppingzone.notification.service.impl.NotificationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private Notification sampleNotification;

    @BeforeEach
    void setUp() {
        sampleNotification = Notification.builder()
                .notificationId(1L)
                .customerId(10L)
                .orderId(501L)
                .type("ORDER_CREATED")
                .message("Order #501 placed successfully")
                .createdAt(LocalDateTime.now())
                .isRead(false)
                .build();
    }

    @Test
    @DisplayName("Process Incoming Event - Saves Notification")
    void processIncomingEvent_Success() {
        when(notificationRepository.save(any(Notification.class))).thenReturn(sampleNotification);

        EventPayloadDto event = EventPayloadDto.builder()
                .eventType("ORDER_CREATED")
                .customerId(10L)
                .orderId(501L)
                .message("Order #501 placed successfully")
                .build();

        assertDoesNotThrow(() -> notificationService.processIncomingEvent(event));
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    @Test
    @DisplayName("Get Notifications By Customer ID - Returns List")
    void getNotificationsByCustomerId_Success() {
        when(notificationRepository.findByCustomerIdOrderByCreatedAtDesc(10L))
                .thenReturn(List.of(sampleNotification));

        List<NotificationDto> results = notificationService.getNotificationsByCustomerId(10L);

        assertEquals(1, results.size());
        assertEquals("ORDER_CREATED", results.get(0).getType());
    }

    @Test
    @DisplayName("Mark Notification As Read - Updates Status")
    void markAsRead_Success() {
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(sampleNotification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        NotificationDto result = notificationService.markAsRead(1L);

        assertTrue(result.isRead());
    }
}
