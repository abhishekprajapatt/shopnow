package com.shopnow.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchFilterDTO {
    private String keyword;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String category;
    private Double minRating;
    private List<String> brands;
    private List<Long> sellerIds;
    private boolean inStockOnly;
    private String sortBy; // price_asc, price_desc, rating, newest, popular
}
