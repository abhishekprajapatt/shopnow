package com.shopnow.service;

import com.shopnow.entity.Coupon;
import com.shopnow.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class CouponService {
    private final CouponRepository couponRepository;

    public Coupon createCoupon(String code, String description, String discountType, BigDecimal discountValue,
            BigDecimal minimumOrderValue, Integer usageLimit, LocalDateTime startDate, LocalDateTime endDate) {
        Coupon coupon = new Coupon();
        coupon.setCode(code.toUpperCase());
        coupon.setDescription(description);
        coupon.setDiscountType(discountType);
        coupon.setDiscountValue(discountValue);
        coupon.setMinimumOrderValue(minimumOrderValue);
        coupon.setUsageLimit(usageLimit);
        coupon.setUsagePerUser(1);
        coupon.setUsedCount(0);
        coupon.setIsActive(true);
        coupon.setStartDate(startDate);
        coupon.setEndDate(endDate);
        return couponRepository.save(coupon);
    }

    public Coupon validateAndApplyCoupon(String code, BigDecimal orderAmount) {
        Coupon coupon = couponRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Coupon not found"));

        if (!coupon.getIsActive()) {
            throw new RuntimeException("Coupon is inactive");
        }

        if (LocalDateTime.now().isBefore(coupon.getStartDate()) || LocalDateTime.now().isAfter(coupon.getEndDate())) {
            throw new RuntimeException("Coupon is not valid for this period");
        }

        if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit()) {
            throw new RuntimeException("Coupon usage limit exceeded");
        }

        if (coupon.getMinimumOrderValue() != null && orderAmount.compareTo(coupon.getMinimumOrderValue()) < 0) {
            throw new RuntimeException("Order amount is below minimum required");
        }

        return coupon;
    }

    public Coupon incrementUsage(Long couponId) {
        Coupon coupon = couponRepository.findById(couponId).orElseThrow(() -> new RuntimeException("Coupon not found"));
        coupon.setUsedCount(coupon.getUsedCount() + 1);
        return couponRepository.save(coupon);
    }

    public BigDecimal calculateDiscount(Coupon coupon, BigDecimal orderAmount) {
        BigDecimal discount = BigDecimal.ZERO;

        if ("PERCENTAGE".equals(coupon.getDiscountType())) {
            discount = orderAmount.multiply(coupon.getDiscountValue()).divide(new BigDecimal("100"));
        } else if ("FIXED".equals(coupon.getDiscountType())) {
            discount = coupon.getDiscountValue();
        }

        if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
            discount = coupon.getMaxDiscountAmount();
        }

        return discount;
    }

    public Page<Coupon> getActiveCoupons(Pageable pageable) {
        return couponRepository.findByIsActive(true, pageable);
    }

    public Coupon getCouponById(Long couponId) {
        return couponRepository.findById(couponId).orElseThrow(() -> new RuntimeException("Coupon not found"));
    }
}
