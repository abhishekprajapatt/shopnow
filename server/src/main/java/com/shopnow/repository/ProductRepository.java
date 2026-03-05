package com.shopnow.repository;

import com.shopnow.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByCategory(String category, Pageable pageable);

    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Product> findBySellerIdAndIsActiveTrue(Long sellerId, Pageable pageable);

    Page<Product> findByIsActiveTrue(Pageable pageable);

    List<Product> findBySellerIdAndIsActiveTrue(Long sellerId);

    @Query("SELECT p FROM Product p WHERE p.isActive = true AND LOWER(p.name) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(p.category) LIKE LOWER(CONCAT('%', ?1, '%'))")
    Page<Product> searchProducts(String keyword, Pageable pageable);

    Optional<Product> findByIdAndIsActiveTrue(Long id);
}
