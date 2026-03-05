package com.shopnow.controller;

import com.shopnow.dto.response.ApiResponse;
import com.shopnow.entity.Coupon;
import com.shopnow.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CouponController {
    private final CouponService couponService;

    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<Coupon>> validateCoupon(@RequestParam String code,
            @RequestParam BigDecimal orderAmount) {
        Coupon coupon = couponService.validateAndApplyCoupon(code, orderAmount);
        BigDecimal discount = couponService.calculateDiscount(coupon, orderAmount);
        return ResponseEntity.ok(new ApiResponse<>(coupon, "Coupon is valid. Discount: " + discount, true));
    }

    @GetMapping("/apply")
    public ResponseEntity<ApiResponse<Object>> applyCoupon(@RequestParam String code,
            @RequestParam BigDecimal orderAmount) {
        Coupon coupon = couponService.validateAndApplyCoupon(code, orderAmount);
        BigDecimal discount = couponService.calculateDiscount(coupon, orderAmount);
        BigDecimal finalAmount = orderAmount.subtract(discount);

        return ResponseEntity.ok(new ApiResponse<>(
                java.util.Map.of(
                        "coupon", coupon.getCode(),
                        "discountAmount", discount,
                        "finalAmount", finalAmount),
                "Coupon applied successfully",
                true));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<Page<Coupon>>> getActiveCoupons(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Coupon> coupons = couponService.getActiveCoupons(PageRequest.of(page, size));
        return ResponseEntity.ok(new ApiResponse<>(coupons, "Active coupons fetched", true));
    }

    @GetMapping("/{couponId}")
    public ResponseEntity<ApiResponse<Coupon>> getCoupon(@PathVariable Long couponId) {
        Coupon coupon = couponService.getCouponById(couponId);
        return ResponseEntity.ok(new ApiResponse<>(coupon, "Coupon fetched successfully", true));
    }
}
