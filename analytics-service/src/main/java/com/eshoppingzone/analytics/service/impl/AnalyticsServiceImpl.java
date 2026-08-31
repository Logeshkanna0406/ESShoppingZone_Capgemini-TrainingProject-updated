package com.eshoppingzone.analytics.service.impl;

import com.eshoppingzone.analytics.dto.AnalyticsSummaryDto;
import com.eshoppingzone.analytics.dto.EventPayloadDto;
import com.eshoppingzone.analytics.entity.AnalyticsEvent;
import com.eshoppingzone.analytics.repository.AnalyticsEventRepository;
import com.eshoppingzone.analytics.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsServiceImpl implements AnalyticsService {

    private final AnalyticsEventRepository eventRepository;

    @Override
    @Transactional
    public void recordEvent(EventPayloadDto dto) {
        AnalyticsEvent event = AnalyticsEvent.builder()
                .eventType(dto.getEventType())
                .orderId(dto.getOrderId())
                .customerId(dto.getCustomerId())
                .amount(dto.getAmount())
                .paymentMethod(dto.getPaymentMethod())
                .status(dto.getStatus())
                .build();

        eventRepository.save(event);
        log.info("Analytics event recorded: type={}, orderId={}, amount={}", dto.getEventType(), dto.getOrderId(), dto.getAmount());
    }

    @Override
    @Transactional(readOnly = true)
    public AnalyticsSummaryDto getPlatformSummary() {
        Long totalOrders = eventRepository.countTotalOrders();
        BigDecimal totalTurnover = eventRepository.sumTotalTurnover();
        Long activeCustomers = eventRepository.countUniqueCustomers();
        Long totalEvents = eventRepository.count();

        List<EventPayloadDto> recent = eventRepository.findTop50ByOrderByOccurredAtDesc()
                .stream()
                .map(e -> EventPayloadDto.builder()
                        .eventType(e.getEventType())
                        .orderId(e.getOrderId())
                        .customerId(e.getCustomerId())
                        .amount(e.getAmount())
                        .paymentMethod(e.getPaymentMethod())
                        .status(e.getStatus())
                        .timestamp(e.getOccurredAt())
                        .build())
                .collect(Collectors.toList());

        return AnalyticsSummaryDto.builder()
                .totalOrders(totalOrders != null ? totalOrders : 0L)
                .totalTurnover(totalTurnover != null ? totalTurnover : BigDecimal.ZERO)
                .activeCustomers(activeCustomers != null ? activeCustomers : 0L)
                .totalEventsCaptured(totalEvents != null ? totalEvents : 0L)
                .recentActivity(recent)
                .build();
    }
}
