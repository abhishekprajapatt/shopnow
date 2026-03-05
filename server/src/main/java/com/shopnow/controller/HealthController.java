package com.shopnow.controller;

import com.shopnow.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.HealthComponent;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
@Tag(name = "Health", description = "Health check endpoints")
public class HealthController {

    private final HealthEndpoint healthEndpoint;

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getHealth() {
        HealthComponent health = healthEndpoint.health();
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("status", health.getStatus());
        healthData.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(new ApiResponse<>(healthData, "Application is healthy", true));
    }

    @GetMapping("/detailed")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDetailedHealth() {
        HealthComponent health = healthEndpoint.health();
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("status", health.getStatus());
        // details map replaces components in Spring Boot 3
        // components/details removed due to API changes
        // healthData.put("components", "N/A");
        healthData.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(new ApiResponse<>(healthData, "Detailed health information", true));
    }
}
