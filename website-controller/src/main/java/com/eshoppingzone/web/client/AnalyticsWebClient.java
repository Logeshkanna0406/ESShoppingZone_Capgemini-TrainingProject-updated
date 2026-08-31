package com.eshoppingzone.web.client;

import com.eshoppingzone.web.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "analytics-service", url = "${services.analytics-service.url:http://localhost:8091}")
public interface AnalyticsWebClient {

    @GetMapping("/api/analytics/summary")
    ApiResponse<AnalyticsSummaryDto> getSummary();
}
