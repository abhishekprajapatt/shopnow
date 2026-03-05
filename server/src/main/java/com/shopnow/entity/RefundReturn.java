package com.shopnow.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "refunds_returns")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefundReturn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "return_number", unique = true, nullable = false)
    private String returnNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "reason", nullable = false)
    private String reason;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "refund_amount")
    private BigDecimal refundAmount;

    @Column(name = "refund_method")
    private String refundMethod;

    @Column(name = "approval_date")
    private LocalDateTime approvalDate;

    @Column(name = "refund_date")
    private LocalDateTime refundDate;

    @Column(name = "approval_comments")
    private String approvalComments;

    @Column(name = "requested_date", nullable = false)
    private LocalDateTime requestedDate;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
