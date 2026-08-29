package com.eshoppingzone.notification.messaging;

import com.eshoppingzone.notification.dto.EventPayloadDto;
import com.eshoppingzone.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(RabbitNotificationListener.class);

    private final NotificationService notificationService;

    public RabbitNotificationListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = "${rabbitmq.queue.notifications:eshopping.notifications.queue}")
    public void handleIncomingEvent(EventPayloadDto event) {
        try {
            log.info("Received RabbitMQ event: {} with orderId: {}", event.getEventType(), event.getOrderId());
            notificationService.processIncomingEvent(event);
        } catch (Exception e) {
            log.error("Error processing RabbitMQ notification event", e);
        }
    }
}
