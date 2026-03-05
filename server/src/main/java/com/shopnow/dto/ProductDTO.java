package com.shopnow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private Double discount;
    private String category;
    private String image;
    private Integer stock;
    private Double rating;
    private Integer reviews;
    private Long sellerId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
