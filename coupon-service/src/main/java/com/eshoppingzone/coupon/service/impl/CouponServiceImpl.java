package com.eshoppingzone.coupon.service.impl;

import com.eshoppingzone.coupon.dto.CouponDto;
import com.eshoppingzone.coupon.dto.CouponValidationResponse;
import com.eshoppingzone.coupon.dto.CreateCouponRequest;
import com.eshoppingzone.coupon.entity.Coupon;
import com.eshoppingzone.coupon.repository.CouponRepository;
import com.eshoppingzone.coupon.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;

    @Override
    @Transactional
    public CouponDto createCoupon(CreateCouponRequest request) {
        String cleanCode = request.getCode() != null ? request.getCode().toUpperCase().trim() : "";
        if (cleanCode.isEmpty()) {
            throw new RuntimeException("Coupon code cannot be empty");
        }
        if (couponRepository.existsByCodeIgnoreCase(cleanCode)) {
            throw new RuntimeException("Coupon with code '" + cleanCode + "' already exists");
        }

        String desc = (request.getDescription() != null && !request.getDescription().trim().isEmpty())
                ? request.getDescription().trim()
                : (cleanCode + " Special Offer");
        LocalDate expiry = request.getExpiryDate() != null ? request.getExpiryDate() : LocalDate.now().plusMonths(6);
        BigDecimal minOrder = request.getMinOrderAmount() != null ? request.getMinOrderAmount() : BigDecimal.ZERO;
        BigDecimal maxDisc = request.getMaxDiscountAmount() != null ? request.getMaxDiscountAmount() : BigDecimal.valueOf(5000.00);
        Double discountPct = request.getDiscountPercent() != null ? request.getDiscountPercent() : 10.0;

        Coupon coupon = Coupon.builder()
                .code(cleanCode)
                .description(desc)
                .discountPercent(discountPct)
                .maxDiscountAmount(maxDisc)
                .minOrderAmount(minOrder)
                .expiryDate(expiry)
                .active(true)
                .build();

        Coupon saved = couponRepository.save(coupon);
        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CouponValidationResponse validateAndApplyCoupon(String code, BigDecimal orderAmount) {
        if (code == null || code.trim().isEmpty()) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .message("Please provide a coupon code")
                    .build();
        }

        Coupon coupon = couponRepository.findByCodeIgnoreCase(code.trim()).orElse(null);

        if (coupon == null) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .message("Invalid coupon code: " + code)
                    .build();
        }

        if (!Boolean.TRUE.equals(coupon.getActive())) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .message("Coupon is inactive")
                    .build();
        }

        if (coupon.getExpiryDate().isBefore(LocalDate.now())) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .message("Coupon has expired on " + coupon.getExpiryDate())
                    .build();
        }

        if (orderAmount == null || orderAmount.compareTo(coupon.getMinOrderAmount()) < 0) {
            return CouponValidationResponse.builder()
                    .valid(false)
                    .message("Minimum order amount of ₹" + coupon.getMinOrderAmount() + " required to use this coupon")
                    .build();
        }

        // Calculate discount
        BigDecimal percentage = BigDecimal.valueOf(coupon.getDiscountPercent()).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal rawDiscount = orderAmount.multiply(percentage).setScale(2, RoundingMode.HALF_UP);

        BigDecimal finalDiscount = rawDiscount.min(coupon.getMaxDiscountAmount());
        BigDecimal finalAmount = orderAmount.subtract(finalDiscount).max(BigDecimal.ZERO);

        return CouponValidationResponse.builder()
                .valid(true)
                .message("Coupon applied successfully! You saved ₹" + finalDiscount)
                .code(coupon.getCode())
                .discountPercent(coupon.getDiscountPercent())
                .discountAmount(finalDiscount)
                .finalAmount(finalAmount)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponDto> getActiveCoupons() {
        return couponRepository.findByActiveTrue().stream()
                .filter(c -> !c.getExpiryDate().isBefore(LocalDate.now()))
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponDto> getAllCoupons() {
        return couponRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void toggleCouponStatus(Long id, boolean active) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new com.eshoppingzone.coupon.exception.ResourceNotFoundException("Coupon not found with id: " + id));
        coupon.setActive(active);
        couponRepository.save(coupon);
    }

    @Override
    @Transactional
    public void deleteCoupon(Long id) {
        if (!couponRepository.existsById(id)) {
            throw new com.eshoppingzone.coupon.exception.ResourceNotFoundException("Coupon not found with id: " + id);
        }
        couponRepository.deleteById(id);
    }

    private CouponDto mapToDto(Coupon coupon) {
        return CouponDto.builder()
                .id(coupon.getId())
                .code(coupon.getCode())
                .description(coupon.getDescription())
                .discountPercent(coupon.getDiscountPercent())
                .maxDiscountAmount(coupon.getMaxDiscountAmount())
                .minOrderAmount(coupon.getMinOrderAmount())
                .expiryDate(coupon.getExpiryDate())
                .active(coupon.getActive())
                .build();
    }
}
