package com.shopnow.controller;

import com.shopnow.dto.SearchFilterDTO;
import com.shopnow.dto.ProductDTO;
import com.shopnow.service.SearchOptimizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Product Search", description = "Optimized search with filters, facets, and suggestions")
public class SearchAPIController {

    private final SearchOptimizationService searchOptimizationService;

    @PostMapping("/filter")
    @Operation(summary = "Search with filters", description = "Search products with multiple filters and sorting")
    public ResponseEntity<Page<ProductDTO>> searchWithFilters(
            @RequestBody SearchFilterDTO searchDTO,
            Pageable pageable) {
        return ResponseEntity.ok(searchOptimizationService.searchWithFilters(searchDTO, pageable));
    }

    @GetMapping("/suggestions")
    @Operation(summary = "Get search suggestions", description = "Get auto-complete suggestions based on query")
    public ResponseEntity<List<String>> getSearchSuggestions(
            @RequestParam String query) {
        return ResponseEntity.ok(searchOptimizationService.getSearchSuggestions(query));
    }

    @GetMapping("/facets")
    @Operation(summary = "Get search facets", description = "Get aggregated search results with facets")
    public ResponseEntity<Map<String, Object>> getSearchFacets(
            @RequestParam String keyword) {
        return ResponseEntity.ok(searchOptimizationService.getSearchFacets(keyword));
    }

    @GetMapping("/trending")
    @Operation(summary = "Get trending searches", description = "Get list of trending search keywords")
    public ResponseEntity<List<String>> getTrendingSearches(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(searchOptimizationService.getTrendingSearches(limit));
    }

    @GetMapping("/did-you-mean")
    @Operation(summary = "Get spell corrections", description = "Get 'Did you mean' suggestions for misspelled queries")
    public ResponseEntity<List<String>> getDidYouMean(
            @RequestParam String query) {
        return ResponseEntity.ok(searchOptimizationService.getDidYouMean(query));
    }

    @GetMapping("/categories")
    @Operation(summary = "Search categories", description = "Get categories matching search query")
    public ResponseEntity<List<String>> searchCategories(
            @RequestParam String query) {
        return ResponseEntity.ok(searchOptimizationService.searchCategories(query));
    }
}
