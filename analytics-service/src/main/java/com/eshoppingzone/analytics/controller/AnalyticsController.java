package com.eshoppingzone.analytics.controller;

import com.eshoppingzone.analytics.dto.AnalyticsSummaryDto;
import com.eshoppingzone.analytics.dto.ApiResponse;
import com.eshoppingzone.analytics.dto.EventPayloadDto;
import com.eshoppingzone.analytics.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Platform Analytics & Business Metrics APIs")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    @Operation(summary = "Get platform-wide turnover, order counts and live activity")
    public ResponseEntity<ApiResponse<AnalyticsSummaryDto>> getSummary() {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getPlatformSummary()));
    }

    @PostMapping("/events")
    @Operation(summary = "Directly record an analytics event")
    public ResponseEntity<ApiResponse<Void>> recordEvent(@RequestBody EventPayloadDto event) {
        analyticsService.recordEvent(event);
        return ResponseEntity.ok(ApiResponse.ok("Event recorded", null));
    }
}
