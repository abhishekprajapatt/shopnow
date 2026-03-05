package com.shopnow.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentRequest {
    private Long orderId;
    private String carrier;
    private String carrierTrackingId;
    private String shippingMethod;
    private String originCity;
    private String originState;
    private String destinationCity;
    private String destinationState;
    private Double estimatedDeliveryDays;
    private String driverId;
    private String vehicleNumber;
}