package com.shopnow.controller;

import com.shopnow.dto.response.ApiResponse;
import com.shopnow.service.SearchService;
import com.shopnow.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/search")
public class SearchController {
    @Autowired
    private SearchService searchService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<Product>>> search(
            @RequestParam String query,
            Pageable pageable) {
        Page<Product> results = searchService.searchProducts(query, pageable);
        return ResponseEntity.ok(new ApiResponse<>(results, "Search results", true));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<Page<Product>>> filterByCategory(
            @PathVariable Long categoryId,
            Pageable pageable) {
        Page<Product> results = searchService.filterByCategory(categoryId, pageable);
        return ResponseEntity.ok(new ApiResponse<>(results, "Category filter results", true));
    }

    @GetMapping("/price")
    public ResponseEntity<ApiResponse<Page<Product>>> filterByPrice(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice,
            Pageable pageable) {
        Page<Product> results = searchService.filterByPriceRange(minPrice, maxPrice, pageable);
        return ResponseEntity.ok(new ApiResponse<>(results, "Price filter results", true));
    }

    @GetMapping("/rating")
    public ResponseEntity<ApiResponse<Page<Product>>> filterByRating(
            @RequestParam Double minRating,
            Pageable pageable) {
        Page<Product> results = searchService.filterByRating(minRating, pageable);
        return ResponseEntity.ok(new ApiResponse<>(results, "Rating filter results", true));
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<ApiResponse<Page<Product>>> filterBySeller(
            @PathVariable Long sellerId,
            Pageable pageable) {
        Page<Product> results = searchService.filterBySeller(sellerId, pageable);
        return ResponseEntity.ok(new ApiResponse<>(results, "Seller filter results", true));
    }

    @GetMapping("/advanced")
    public ResponseEntity<ApiResponse<Page<Product>>> advancedSearch(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Double minRating,
            Pageable pageable) {
        Page<Product> results = searchService.advancedSearch(query, categoryId, minPrice, maxPrice, minRating,
                pageable);
        return ResponseEntity.ok(new ApiResponse<>(results, "Advanced search results", true));
    }
}
