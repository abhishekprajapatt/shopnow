package com.shopnow.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_qna")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductQnA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "questioner_id", nullable = false)
    private User questioner;

    @Column(name = "question", nullable = false, length = 1000)
    private String question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responder_id")
    private User responder;

    @Column(name = "answer", length = 2000)
    private String answer;

    @Column(name = "is_answered", nullable = false)
    private Boolean isAnswered;

    @Column(name = "helpful_count", nullable = false)
    private Integer helpfulCount;

    @Column(name = "unhelpful_count", nullable = false)
    private Integer unhelpfulCount;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "answered_date")
    private LocalDateTime answeredDate;
}
