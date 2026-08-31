package com.eshoppingzone.analytics.service;

import com.eshoppingzone.analytics.dto.AnalyticsSummaryDto;
import com.eshoppingzone.analytics.dto.EventPayloadDto;

public interface AnalyticsService {
    void recordEvent(EventPayloadDto event);
    AnalyticsSummaryDto getPlatformSummary();
}
