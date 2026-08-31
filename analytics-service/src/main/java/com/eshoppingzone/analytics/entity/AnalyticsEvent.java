package com.eshoppingzone.analytics.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "analytics_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String eventType; // e.g. ORDER_CREATED, ORDER_DELIVERED, ORDER_CANCELLED

    private Long orderId;

    private Long customerId;

    @Column(precision = 12, scale = 2)
    private BigDecimal amount;

    private String paymentMethod;

    private String status;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime occurredAt;
}
