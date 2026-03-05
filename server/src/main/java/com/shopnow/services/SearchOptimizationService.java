package com.shopnow.service;

import com.shopnow.dto.SearchFilterDTO;
import com.shopnow.dto.ProductDTO;
import com.shopnow.entity.Product;
import com.shopnow.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class SearchOptimizationService {

    private final ProductRepository productRepository;

    @Value("${search.enable-fuzzy:true}")
    private boolean enableFuzzySearch;

    @Value("${search.fuzzy-distance:2}")
    private int fuzzyDistance;

    /**
     * Multi-criteria search with filters
     */
    @Cacheable(value = "search_optimization", key = "#search.keyword + '-' + #search.minPrice + '-' + #search.maxPrice + '-' + #search.category + '-' + #pageable.pageNumber")
    public Page<ProductDTO> searchWithFilters(SearchFilterDTO search, Pageable pageable) {
        log.info("Search optimization with criteria: {}", search);

        List<Product> results = productRepository.findAll().stream()
                .filter(Product::getIsActive)
                .filter(p -> matchesKeyword(p, search.getKeyword()))
                .filter(p -> matchesPriceRange(p, search.getMinPrice(), search.getMaxPrice()))
                .filter(p -> matchesCategory(p, search.getCategory()))
                .filter(p -> matchesRatingFilter(p, search.getMinRating()))
                .filter(p -> matchesBrand(p, search.getBrands()))
                .filter(p -> matchesStock(p, search.isInStockOnly()))
                .filter(p -> matchesSeller(p, search.getSellerIds()))
                .sorted((p1, p2) -> {
                    // Sort based on sorting preference
                    if ("price_asc".equals(search.getSortBy())) {
                        return p1.getPrice().compareTo(p2.getPrice());
                    } else if ("price_desc".equals(search.getSortBy())) {
                        return p2.getPrice().compareTo(p1.getPrice());
                    } else if ("rating".equals(search.getSortBy())) {
                        return p2.getRating().compareTo(p1.getRating());
                    } else if ("newest".equals(search.getSortBy())) {
                        return p2.getCreatedAt().compareTo(p1.getCreatedAt());
                    } else if ("popular".equals(search.getSortBy())) {
                        // Sort by total sales and rating
                        long score1 = (long) (p1.getRating() * p1.getTotalSales());
                        long score2 = (long) (p2.getRating() * p2.getTotalSales());
                        return Long.compare(score2, score1);
                    }
                    return 0;
                })
                .collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), results.size());
        List<ProductDTO> pageContent = results.subList(start, end).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageImpl<>(pageContent, pageable, results.size());
    }

    /**
     * Get auto-complete suggestions for search
     */
    @Cacheable(value = "search_suggestions", key = "#query.substring(0, Math.min(#query.length(), 10))")
    public List<String> getSearchSuggestions(String query) {
        log.debug("Getting search suggestions for: {}", query);
        return productRepository.findAll().stream()
                .map(Product::getName)
                .filter(name -> name.toLowerCase().contains(query.toLowerCase()))
                .distinct()
                .limit(10)
                .collect(Collectors.toList());
    }

    /**
     * Get faceted search results with aggregations
     */
    public Map<String, Object> getSearchFacets(String keyword) {
        log.info("Getting faceted search for: {}", keyword);

        List<Product> results = productRepository.findAll().stream()
                .filter(Product::getIsActive)
                .filter(p -> matchesKeyword(p, keyword))
                .collect(Collectors.toList());

        Map<String, Object> facets = new HashMap<>();

        // Price ranges
        Map<String, Long> priceRanges = new LinkedHashMap<>();
        priceRanges.put("0-1000", results.stream()
                .filter(p -> p.getPrice().compareTo(BigDecimal.valueOf(1000)) < 0)
                .count());
        priceRanges.put("1000-5000", results.stream()
                .filter(p -> p.getPrice().compareTo(BigDecimal.valueOf(1000)) >= 0 &&
                        p.getPrice().compareTo(BigDecimal.valueOf(5000)) < 0)
                .count());
        priceRanges.put("5000-10000", results.stream()
                .filter(p -> p.getPrice().compareTo(BigDecimal.valueOf(5000)) >= 0 &&
                        p.getPrice().compareTo(BigDecimal.valueOf(10000)) < 0)
                .count());
        priceRanges.put("10000+", results.stream()
                .filter(p -> p.getPrice().compareTo(BigDecimal.valueOf(10000)) >= 0)
                .count());
        facets.put("priceRanges", priceRanges);

        // Categories
        Map<String, Long> categories = results.stream()
                .collect(Collectors.groupingBy(Product::getCategory, Collectors.counting()));
        facets.put("categories", categories);

        // Ratings
        Map<String, Long> ratings = new TreeMap<>(Collections.reverseOrder());
        for (double rating = 5.0; rating >= 1.0; rating -= 1.0) {
            final double minRating = rating - 1.0;
            long count = results.stream()
                    .filter(p -> p.getRating() >= minRating && p.getRating() < rating)
                    .count();
            if (count > 0) {
                ratings.put(String.format("%.1f+", minRating), count);
            }
        }
        facets.put("ratings", ratings);

        // Brands (if available)
        Map<String, Long> brands = results.stream()
                .filter(p -> p.getBrand() != null)
                .collect(Collectors.groupingBy(Product::getBrand, Collectors.counting()));
        facets.put("brands", brands);

        // Stock status
        Map<String, Long> stock = new LinkedHashMap<>();
        stock.put("In Stock", results.stream().filter(p -> p.getStock() > 0).count());
        stock.put("Out of Stock", results.stream().filter(p -> p.getStock() == 0).count());
        facets.put("stock", stock);

        return facets;
    }

    /**
     * Get trending search keywords
     */
    @Cacheable(value = "trending_searches", key = "'trending'")
    public List<String> getTrendingSearches(int limit) {
        log.debug("Getting trending searches");
        return productRepository.findAll().stream()
                .filter(p -> p.getTotalSales() > 50)
                .map(Product::getName)
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Spell checker and did-you-mean suggestions
     */
    public List<String> getDidYouMean(String query) {
        log.debug("Getting did-you-mean suggestions for: {}", query);
        if (!enableFuzzySearch) {
            return Collections.emptyList();
        }

        return productRepository.findAll().stream()
                .map(Product::getName)
                .filter(name -> calculateLevenshteinDistance(query, name) <= fuzzyDistance)
                .distinct()
                .limit(5)
                .collect(Collectors.toList());
    }

    /**
     * Search with filters - returning distinct categories found
     */
    public List<String> searchCategories(String query) {
        return productRepository.findAll().stream()
                .filter(p -> p.getIsActive())
                .filter(p -> matchesKeyword(p, query))
                .map(Product::getCategory)
                .distinct()
                .collect(Collectors.toList());
    }

    // ==================== Private Helper Methods ====================

    private boolean matchesKeyword(Product product, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String lowerKeyword = keyword.toLowerCase();
        return product.getName().toLowerCase().contains(lowerKeyword) ||
                product.getDescription().toLowerCase().contains(lowerKeyword) ||
                (product.getBrand() != null && product.getBrand().toLowerCase().contains(lowerKeyword));
    }

    private boolean matchesPriceRange(Product product, BigDecimal minPrice, BigDecimal maxPrice) {
        if (minPrice != null && product.getPrice().compareTo(minPrice) < 0) {
            return false;
        }
        if (maxPrice != null && product.getPrice().compareTo(maxPrice) > 0) {
            return false;
        }
        return true;
    }

    private boolean matchesCategory(Product product, String category) {
        if (category == null || category.isBlank()) {
            return true;
        }
        return product.getCategory().equalsIgnoreCase(category);
    }

    private boolean matchesRatingFilter(Product product, Double minRating) {
        if (minRating == null) {
            return true;
        }
        return product.getRating() >= minRating;
    }

    private boolean matchesBrand(Product product, List<String> brands) {
        if (brands == null || brands.isEmpty()) {
            return true;
        }
        return product.getBrand() != null && brands.contains(product.getBrand());
    }

    private boolean matchesStock(Product product, boolean inStockOnly) {
        if (!inStockOnly) {
            return true;
        }
        return product.getStock() > 0;
    }

    private boolean matchesSeller(Product product, List<Long> sellerIds) {
        if (sellerIds == null || sellerIds.isEmpty()) {
            return true;
        }
        return sellerIds.contains(product.getSeller().getId());
    }

    private int calculateLevenshteinDistance(String s1, String s2) {
        s1 = s1.toLowerCase();
        s2 = s2.toLowerCase();
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];

        for (int i = 0; i <= s1.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= s2.length(); j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(Math.min(dp[i - 1][j], dp[i][j - 1]), dp[i - 1][j - 1]);
                }
            }
        }
        return dp[s1.length()][s2.length()];
    }

    private ProductDTO convertToDTO(Product product) {
        return new ProductDTO(); // Placeholder
    }
}
