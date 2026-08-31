package com.eshoppingzone.coupon.controller;

import com.eshoppingzone.coupon.dto.*;
import com.eshoppingzone.coupon.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
@Tag(name = "Coupons", description = "Coupon & Promo Code Management APIs")
public class CouponController {

    private final CouponService couponService;

    @PostMapping
    @Operation(summary = "Create a new discount coupon")
    public ResponseEntity<ApiResponse<CouponDto>> createCoupon(@Valid @RequestBody CreateCouponRequest request) {
        CouponDto coupon = couponService.createCoupon(request);
        return new ResponseEntity<>(ApiResponse.ok("Coupon created successfully", coupon), HttpStatus.CREATED);
    }

    @GetMapping("/validate")
    @Operation(summary = "Validate and calculate discount for an order")
    public ResponseEntity<ApiResponse<CouponValidationResponse>> validateCoupon(
            @RequestParam String code,
            @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(ApiResponse.ok(couponService.validateAndApplyCoupon(code, amount)));
    }

    @GetMapping("/active")
    @Operation(summary = "Get list of active public coupons")
    public ResponseEntity<ApiResponse<List<CouponDto>>> getActiveCoupons() {
        return ResponseEntity.ok(ApiResponse.ok(couponService.getActiveCoupons()));
    }

    @GetMapping
    @Operation(summary = "Get all coupons (Admin)")
    public ResponseEntity<ApiResponse<List<CouponDto>>> getAllCoupons() {
        return ResponseEntity.ok(ApiResponse.ok(couponService.getAllCoupons()));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Enable or disable a coupon")
    public ResponseEntity<ApiResponse<Void>> toggleStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {
        couponService.toggleCouponStatus(id, active);
        return ResponseEntity.ok(ApiResponse.ok("Coupon status updated", null));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a coupon")
    public ResponseEntity<ApiResponse<Void>> deleteCoupon(@PathVariable Long id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.ok(ApiResponse.ok("Coupon deleted", null));
    }
}
