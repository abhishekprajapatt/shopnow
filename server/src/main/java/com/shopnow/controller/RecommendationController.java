package com.shopnow.controller;

import com.shopnow.dto.ProductDTO;
import com.shopnow.service.RecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Recommendations", description = "AI-powered product recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/personalized")
    @Operation(summary = "Get personalized recommendations", description = "Get AI-powered personalized recommendations based on user history")
    public ResponseEntity<List<ProductDTO>> getPersonalizedRecommendations(
            @RequestParam(defaultValue = "12") int limit,
            Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        return ResponseEntity.ok(recommendationService.getPersonalizedRecommendations(userId, limit));
    }

    @GetMapping("/trending")
    @Operation(summary = "Get trending products", description = "Get currently trending products")
    public ResponseEntity<List<ProductDTO>> getTrendingProducts(
            @RequestParam(defaultValue = "12") int limit) {
        return ResponseEntity.ok(recommendationService.getTrendingProducts(limit).stream()
                .limit(limit)
                .map(p -> new ProductDTO()) // Convert to DTO
                .toList());
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Get category recommendations", description = "Get recommendations for specific category")
    public ResponseEntity<List<ProductDTO>> getCategoryRecommendations(
            @PathVariable String category,
            @RequestParam(defaultValue = "12") int limit) {
        return ResponseEntity.ok(recommendationService.getCategoryRecommendations(category, limit));
    }

    @GetMapping("/collaborative")
    @Operation(summary = "Get collaborative recommendations", description = "Get recommendations based on similar customers")
    public ResponseEntity<List<ProductDTO>> getCollaborativeRecommendations(
            @RequestParam(defaultValue = "12") int limit,
            Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        return ResponseEntity.ok(recommendationService.getCollaborativeRecommendations(userId, limit));
    }

    @GetMapping("/ai")
    @Operation(summary = "Get AI recommendations", description = "Get AI-powered recommendations using OpenRoute API")
    public Mono<ResponseEntity<List<ProductDTO>>> getAIRecommendations(
            @RequestParam String context,
            @RequestParam(defaultValue = "12") int limit,
            Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        return recommendationService.getAIRecommendations(userId, context, limit)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/frequently-bought-together/{productId}")
    @Operation(summary = "Get frequently bought together", description = "Get products frequently bought with this product")
    public ResponseEntity<List<ProductDTO>> getFrequentlyBoughtTogether(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "6") int limit) {
        return ResponseEntity.ok(recommendationService.getFrequentlyBoughtTogether(productId, limit));
    }
}
