package com.eshoppingzone.web.client;

import com.eshoppingzone.web.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@FeignClient(name = "coupon-service", url = "${services.coupon-service.url:http://localhost:8089}")
public interface CouponWebClient {

    @PostMapping("/api/coupons")
    ApiResponse<CouponDto> createCoupon(@RequestBody CreateCouponRequest request);

    @GetMapping("/api/coupons/validate")
    ApiResponse<CouponValidationResponse> validateCoupon(@RequestParam("code") String code, @RequestParam("amount") BigDecimal amount);

    @GetMapping("/api/coupons/active")
    ApiResponse<List<CouponDto>> getActiveCoupons();

    @GetMapping("/api/coupons")
    ApiResponse<List<CouponDto>> getAllCoupons();

    @PutMapping("/api/coupons/{id}/status")
    ApiResponse<Void> toggleStatus(@PathVariable("id") Long id, @RequestParam("active") boolean active);

    @DeleteMapping("/api/coupons/{id}")
    ApiResponse<Void> deleteCoupon(@PathVariable("id") Long id);
}
