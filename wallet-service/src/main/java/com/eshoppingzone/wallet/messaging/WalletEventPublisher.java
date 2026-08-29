package com.eshoppingzone.wallet.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WalletEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(WalletEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.events:eshopping.events}")
    private String exchange;

    public WalletEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishEvent(String routingKey, WalletEvent event) {
        try {
            log.info("Publishing wallet event: {} with routing key: {}", event.getEventType(), routingKey);
            rabbitTemplate.convertAndSend(exchange, routingKey, event);
        } catch (Exception e) {
            log.error("Failed to publish RabbitMQ event: {}. Messaging broker might be temporarily unreachable.", event.getEventType(), e);
        }
    }
}
