package com.shopnow.repository;

import com.shopnow.entity.ProductQnA;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductQnARepository extends JpaRepository<ProductQnA, Long> {
    Page<ProductQnA> findByProductId(Long productId, Pageable pageable);

    Page<ProductQnA> findByProductIdAndIsAnsweredTrue(Long productId, Pageable pageable);

    Page<ProductQnA> findByQuestionerId(Long userId, Pageable pageable);
}
