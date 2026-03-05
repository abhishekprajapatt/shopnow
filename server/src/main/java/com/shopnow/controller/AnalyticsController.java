package com.shopnow.controller;

import com.shopnow.dto.response.ApiResponse;
import com.shopnow.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/sales")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSalesAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Map<String, Object> analytics = analyticsService.getSalesAnalytics(startDate, endDate);
        return ResponseEntity.ok(new ApiResponse<>(analytics, "Sales analytics", true));
    }

    @GetMapping("/payments")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPaymentAnalytics() {
        Map<String, Object> analytics = analyticsService.getPaymentAnalytics();
        return ResponseEntity.ok(new ApiResponse<>(analytics, "Payment analytics", true));
    }

    @GetMapping("/returns")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getReturnAnalytics() {
        Map<String, Object> analytics = analyticsService.getReturnAnalytics();
        return ResponseEntity.ok(new ApiResponse<>(analytics, "Return analytics", true));
    }

    @GetMapping("/customers")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCustomerAnalytics() {
        Map<String, Object> analytics = analyticsService.getCustomerAnalytics();
        return ResponseEntity.ok(new ApiResponse<>(analytics, "Customer analytics", true));
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProductAnalytics() {
        Map<String, Object> analytics = analyticsService.getProductAnalytics();
        return ResponseEntity.ok(new ApiResponse<>(analytics, "Product analytics", true));
    }
}
