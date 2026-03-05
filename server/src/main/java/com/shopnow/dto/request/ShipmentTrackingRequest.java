package com.shopnow.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentTrackingRequest {
    private Long shipmentId;
    private String status;
    private String location;
    private String city;
    private String state;
    private String description;
    private Double latitude;
    private Double longitude;
}