package com.shopnow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentDTO {
    private Long id;
    private Long orderId;
    private String trackingNumber;
    private String status;
    private String shippingMethod;
    private String carrier;
    private String carrierTrackingId;
    private LocalDateTime shippedDate;
    private LocalDateTime deliveredDate;
    private String originCity;
    private String originState;
    private String destinationCity;
    private String destinationState;
    private Double estimatedDeliveryDays;
    private String driverId;
    private String vehicleNumber;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Set<ShipmentTrackingDTO> trackingHistory;
}