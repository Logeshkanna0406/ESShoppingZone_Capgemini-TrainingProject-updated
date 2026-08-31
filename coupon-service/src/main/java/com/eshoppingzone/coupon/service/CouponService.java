package com.eshoppingzone.coupon.service;

import com.eshoppingzone.coupon.dto.CouponDto;
import com.eshoppingzone.coupon.dto.CouponValidationResponse;
import com.eshoppingzone.coupon.dto.CreateCouponRequest;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {
    CouponDto createCoupon(CreateCouponRequest request);
    CouponValidationResponse validateAndApplyCoupon(String code, BigDecimal orderAmount);
    List<CouponDto> getActiveCoupons();
    List<CouponDto> getAllCoupons();
    void toggleCouponStatus(Long id, boolean active);
    void deleteCoupon(Long id);
}
