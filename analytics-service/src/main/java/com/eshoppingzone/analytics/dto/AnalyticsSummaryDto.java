package com.eshoppingzone.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsSummaryDto {
    private Long totalOrders;
    private BigDecimal totalTurnover;
    private Long activeCustomers;
    private Long totalEventsCaptured;
    private List<EventPayloadDto> recentActivity;
}
