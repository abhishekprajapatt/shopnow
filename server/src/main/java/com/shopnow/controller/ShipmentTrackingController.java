package com.shopnow.controller;

import com.shopnow.dto.response.ApiResponse;
import com.shopnow.service.ShipmentTrackingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tracking")
@CrossOrigin(origins = "*")
public class ShipmentTrackingController {
    @Autowired
    private ShipmentTrackingService shipmentTrackingService;

    @PostMapping
    public ResponseEntity<ApiResponse<String>> createTracking(@RequestBody String request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<String>(null, "Tracking created", true, "success"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> getTrackingById(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>("Tracking retrieved", true, "data"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<String>> getAllTracking() {
        return ResponseEntity.ok(new ApiResponse<>("All tracking", true, "list"));
    }

    @GetMapping("/shipment/{shipmentId}")
    public ResponseEntity<ApiResponse<String>> getTrackingByShipmentId(@PathVariable Long shipmentId) {
        return ResponseEntity.ok(new ApiResponse<>("Tracking by shipment", true, "list"));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<String>> getTrackingByStatus(@PathVariable String status) {
        return ResponseEntity.ok(new ApiResponse<>("Tracking by status", true, "list"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTracking(@PathVariable Long id) {
        return ResponseEntity.noContent().build();
    }
}