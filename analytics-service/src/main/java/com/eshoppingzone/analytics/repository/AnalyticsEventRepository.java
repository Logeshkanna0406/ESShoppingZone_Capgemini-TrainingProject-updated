package com.eshoppingzone.analytics.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.eshoppingzone.analytics.entity.AnalyticsEvent;

@Repository
public interface AnalyticsEventRepository extends JpaRepository<AnalyticsEvent, Long> {
    List<AnalyticsEvent> findTop50ByOrderByOccurredAtDesc();

    @Query("SELECT COUNT(e) FROM AnalyticsEvent e WHERE e.eventType = 'ORDER_CREATED'")
    Long countTotalOrders();

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM AnalyticsEvent e WHERE e.eventType = 'ORDER_CREATED'")
    BigDecimal sumTotalTurnover();

    @Query("SELECT COUNT(DISTINCT e.customerId) FROM AnalyticsEvent e")
    Long countUniqueCustomers();
}
