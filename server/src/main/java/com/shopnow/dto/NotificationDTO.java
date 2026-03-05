package com.shopnow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationDTO {
    private Long id;
    private String title;
    private String message;
    private String type;
    private String referenceType;
    private Long referenceId;
    private Boolean read;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;

    // additional context fields
    private Long orderId;
    private Long paymentId;
    private Long shipmentId;
    private LocalDateTime timestamp;
    private String promoCode;
    private Long productId;
    private Long senderId;
    private String status;
    private String trackingNumber;
    private Double discount;
    private String priority;
}
