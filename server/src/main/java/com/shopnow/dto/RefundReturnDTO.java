package com.shopnow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefundReturnDTO {
    private Long id;
    private String returnNumber;
    private Long orderId;
    private Long userId;
    private String status;
    private String reason;
    private String description;
    private BigDecimal refundAmount;
    private String refundMethod;
    private LocalDateTime requestedDate;
    private LocalDateTime approvalDate;
    private LocalDateTime refundDate;
}
