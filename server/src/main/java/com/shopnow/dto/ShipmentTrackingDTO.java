package com.shopnow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentTrackingDTO {
    private Long id;
    private Long shipmentId;
    private String status;
    private String location;
    private String city;
    private String state;
    private String description;
    private LocalDateTime timestamp;
    private Double latitude;
    private Double longitude;
}