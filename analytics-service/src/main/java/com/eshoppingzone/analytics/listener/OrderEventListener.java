package com.eshoppingzone.analytics.listener;

import com.eshoppingzone.analytics.dto.EventPayloadDto;
import com.eshoppingzone.analytics.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventListener {

    private final AnalyticsService analyticsService;

    @RabbitListener(queues = "${rabbitmq.queue.analytics.name:eshopping.analytics.queue}")
    public void handleOrderEvent(EventPayloadDto event) {
        try {
            log.info("Received event for analytics: {}", event);
            analyticsService.recordEvent(event);
        } catch (Exception e) {
            log.error("Failed to process analytics event: {}", e.getMessage(), e);
        }
    }
}
