package com.shopnow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductQnADTO {
    private Long id;
    private Long productId;
    private String productName;
    private Long questionerId;
    private String questionerName;
    private String question;
    private String answer;
    private Long responderId;
    private String responderName;
    private Boolean isAnswered;
    private Integer helpfulCount;
    private Integer unhelpfulCount;
    private LocalDateTime createdAt;
    private LocalDateTime answeredDate;
}
