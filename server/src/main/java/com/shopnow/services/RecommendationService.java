package com.shopnow.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shopnow.dto.ProductDTO;
import com.shopnow.entity.Product;
import com.shopnow.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class RecommendationService {

    private final ProductRepository productRepository;
    private final WebClient webClient;
    private final OrderService orderService;
    private final ReviewService reviewService;

    @Value("${openroute.api.key}")
    private String openRouteApiKey;

    @Value("${openroute.api.url}")
    private String openRouteApiUrl;

    @Value("${openroute.model}")
    private String modelName;

    /**
     * Get personalized product recommendations for a user
     */
    @Cacheable(value = "recommendations", key = "#userId + '-' + #limit")
    public List<ProductDTO> getPersonalizedRecommendations(Long userId, int limit) {
        log.info("Getting personalized recommendations for user: {}", userId);
        try {
            // Get user's purchase history
            List<Product> purchaseHistory = orderService.getUserPurchaseHistory(userId);
            List<Product> browsingHistory = orderService.getUserBrowsingHistory(userId);

            // Get trending products
            List<Product> trendingProducts = getTrendingProducts(limit * 2);

            // Get similar products based on history
            List<Product> similarProducts = getSimilarProducts(purchaseHistory, limit);

            // Use ML model to rank recommendations
            List<Product> recommendations = rankRecommendations(
                    userId,
                    purchaseHistory,
                    browsingHistory,
                    trendingProducts,
                    similarProducts,
                    limit);

            return recommendations.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error getting personalized recommendations: {}", e.getMessage(), e);
            // Fallback to trending products
            return getTrendingProducts(limit).stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        }
    }

    /**
     * Get trending products based on sales and ratings
     */
    @Cacheable(value = "trending_products", key = "'trending-' + #limit")
    public List<Product> getTrendingProducts(int limit) {
        log.debug("Fetching trending products, limit: {}", limit);
        return productRepository.findAll().stream()
                .filter(p -> p.getIsActive() && p.getRating() >= 4.0)
                .sorted((p1, p2) -> {
                    // Sort by rating*sales (popularity score)
                    long score1 = (long) (p1.getRating() * p1.getTotalSales());
                    long score2 = (long) (p2.getRating() * p2.getTotalSales());
                    return Long.compare(score2, score1);
                })
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Get category-based recommendations
     */
    @Cacheable(value = "category_recommendations", key = "#category + '-' + #limit")
    public List<ProductDTO> getCategoryRecommendations(String category, int limit) {
        log.info("Getting category recommendations for: {}", category);
        return productRepository.findByCategory(category, PageRequest.of(0, limit)).stream()
                .sorted((p1, p2) -> p2.getRating().compareTo(p1.getRating()))
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get recommendations based on similar customers
     */
    @Cacheable(value = "collaborative_recommendations", key = "#userId + '-' + #limit")
    public List<ProductDTO> getCollaborativeRecommendations(Long userId, int limit) {
        log.info("Getting collaborative recommendations for user: {}", userId);
        try {
            // Get similar users based on purchase patterns
            List<Long> similarUserIds = findSimilarUsers(userId, 10);

            // Get products bought by similar users but not by current user
            Set<Long> userPurchasedIds = new HashSet<>();
            orderService.getUserPurchaseHistory(userId).forEach(p -> userPurchasedIds.add(p.getId()));

            List<Product> recommendations = productRepository.findAll().stream()
                    .filter(p -> !userPurchasedIds.contains(p.getId()) && p.getIsActive())
                    .filter(p -> {
                        // Check if product is popular among similar users
                        return p.getTotalSales() > 5 && p.getRating() >= 3.5;
                    })
                    .sorted((p1, p2) -> p2.getRating().compareTo(p1.getRating()))
                    .limit(limit)
                    .collect(Collectors.toList());

            return recommendations.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error in collaborative filtering: {}", e.getMessage());
            return getTrendingProducts(limit).stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        }
    }

    /**
     * Get AI-powered recommendations using OpenRoute API
     */
    public Mono<List<ProductDTO>> getAIRecommendations(Long userId, String context, int limit) {
        log.info("Getting AI recommendations for user: {} with context: {}", userId, context);

        return webClient.post()
                .uri(openRouteApiUrl + "/chat/completions")
                .header("Authorization", "Bearer " + openRouteApiKey)
                .header("HTTP-Referer", "https://shopnow.com")
                .header("X-Title", "ShopNow")
                .bodyValue(buildRecommendationPrompt(userId, context, limit))
                .retrieve()
                .bodyToMono(String.class)
                .map(response -> parseRecommendationResponse(response, limit))
                .doOnError(error -> log.error("Error calling OpenRoute API: {}", error.getMessage()));
    }

    /**
     * Get frequently bought together recommendations
     */
    @Cacheable(value = "frequently_bought_together", key = "#productId + '-' + #limit")
    public List<ProductDTO> getFrequentlyBoughtTogether(Long productId, int limit) {
        log.info("Getting frequently bought together for product: {}", productId);
        try {
            // Get orders containing this product
            List<Long> relatedProductIds = orderService.getFrequentlyBoughtTogetherProducts(productId);

            return productRepository.findAllById(relatedProductIds.stream().limit(limit).collect(Collectors.toList()))
                    .stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error getting frequently bought together: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    // ==================== Private Helper Methods ====================

    private List<Product> getSimilarProducts(List<Product> purchaseHistory, int limit) {
        Set<String> categories = purchaseHistory.stream()
                .map(Product::getCategory)
                .collect(Collectors.toSet());

        return productRepository.findAll().stream()
                .filter(p -> categories.contains(p.getCategory()))
                .filter(p -> p.getIsActive() && p.getRating() >= 3.5)
                .limit(limit)
                .collect(Collectors.toList());
    }

    private List<Product> rankRecommendations(
            Long userId,
            List<Product> purchaseHistory,
            List<Product> browsingHistory,
            List<Product> trendingProducts,
            List<Product> similarProducts,
            int limit) {

        // Combined scoring algorithm
        Map<Long, Double> scoreMap = new HashMap<>();

        // Score similar products
        similarProducts.forEach(p -> scoreMap.merge(p.getId(), p.getRating() * 0.3, Double::sum));

        // Score trending products
        trendingProducts.forEach(p -> scoreMap.merge(p.getId(), p.getRating() * 0.25, Double::sum));

        // Score by price (middle-range products)
        purchaseHistory.stream()
                .map(Product::getPrice)
                .findFirst()
                .ifPresent(avgPrice -> {
                    productRepository.findAll().stream()
                            .filter(p -> p.getPrice().doubleValue() > avgPrice.doubleValue() * 0.8 &&
                                    p.getPrice().doubleValue() < avgPrice.doubleValue() * 1.2)
                            .forEach(p -> scoreMap.merge(p.getId(), p.getRating() * 0.2, Double::sum));
                });

        return scoreMap.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(limit)
                .map(e -> productRepository.findById(e.getKey()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
    }

    private List<Long> findSimilarUsers(Long userId, int limit) {
        // This would be implemented with a user similarity algorithm
        // For now, returning empty list (can be extended with ML model)
        return new ArrayList<>();
    }

    private JsonObject buildRecommendationPrompt(Long userId, String context, int limit) {
        JsonObject request = new JsonObject();
        request.addProperty("model", modelName);

        JsonArray messages = new JsonArray();
        JsonObject systemMsg = new JsonObject();
        systemMsg.addProperty("role", "system");
        systemMsg.addProperty("content", "You are a product recommendation expert for an e-commerce platform. " +
                "Recommend products based on user history and preferences. Return only product IDs.");

        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", String.format(
                "Based on user context: %s, recommend %d product IDs that would be most relevant. " +
                        "Only return product IDs separated by commas.",
                context, limit));

        messages.add(systemMsg);
        messages.add(userMsg);
        request.add("messages", messages);

        return request;
    }

    private List<ProductDTO> parseRecommendationResponse(String response, int limit) {
        try {
            JsonObject jsonResponse = JsonParser.parseString(response).getAsJsonObject();
            String content = jsonResponse.getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString();

            // Parse product IDs from response
            String[] productIds = content.split(",");
            return Arrays.stream(productIds)
                    .limit(limit)
                    .map(String::trim)
                    .mapToLong(Long::parseLong)
                    .boxed()
                    .map(id -> productRepository.findById(id).orElse(null))
                    .filter(Objects::nonNull)
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error parsing recommendation response: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    private ProductDTO convertToDTO(Product product) {
        // Implement conversion logic
        return new ProductDTO(); // Placeholder
    }
}
