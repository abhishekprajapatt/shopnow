package com.shopnow.service;

import com.shopnow.entity.Product;
import com.shopnow.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class SearchService {
    @Autowired
    private ProductRepository productRepository;

    public Page<Product> searchProducts(String query, Pageable pageable) {
        List<Product> allProducts = productRepository.findAll();
        List<Product> filtered = allProducts.stream()
                .filter(p -> p.getName().toLowerCase().contains(query.toLowerCase()))
                .toList();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        return new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
    }

    public Page<Product> filterByCategory(Long categoryId, Pageable pageable) {
        List<Product> allProducts = productRepository.findAll();
        List<Product> filtered = allProducts.stream()
                .filter(p -> p.getCategory() != null && p.getCategory().equalsIgnoreCase(categoryId.toString()))
                .toList();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        return new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
    }

    public Page<Product> filterByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        List<Product> allProducts = productRepository.findAll();
        List<Product> filtered = allProducts.stream()
                .filter(p -> p.getPrice().compareTo(minPrice) >= 0 && p.getPrice().compareTo(maxPrice) <= 0)
                .toList();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        return new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
    }

    public Page<Product> filterByRating(Double minRating, Pageable pageable) {
        List<Product> allProducts = productRepository.findAll();
        List<Product> filtered = allProducts.stream()
                .filter(p -> p.getRating() != null && p.getRating() >= minRating)
                .toList();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        return new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
    }

    public Page<Product> filterBySeller(Long sellerId, Pageable pageable) {
        List<Product> allProducts = productRepository.findAll();
        List<Product> filtered = allProducts.stream()
                .filter(p -> p.getSeller() != null && p.getSeller().getId().equals(sellerId))
                .toList();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        return new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
    }

    public Page<Product> advancedSearch(String query, Long categoryId, BigDecimal minPrice,
            BigDecimal maxPrice, Double minRating, Pageable pageable) {
        List<Product> allProducts = productRepository.findAll();
        List<Product> filtered = allProducts.stream()
                .filter(p -> (query == null || p.getName().toLowerCase().contains(query.toLowerCase())) &&
                        (categoryId == null
                                || (p.getCategory() != null && p.getCategory().equalsIgnoreCase(categoryId.toString())))
                        &&
                        (minPrice == null || p.getPrice().compareTo(minPrice) >= 0) &&
                        (maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0) &&
                        (minRating == null || (p.getRating() != null && p.getRating() >= minRating)))
                .toList();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        return new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
    }
}
