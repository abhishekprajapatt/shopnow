package com.shopnow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CouponApplyResponse {
    private CouponDTO coupon;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
}
