package com.shopnow.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReviewService {

    public org.springframework.data.domain.Page<com.shopnow.dto.ReviewDTO> getProductReviews(Long productId,
            org.springframework.data.domain.Pageable pageable) {
        return org.springframework.data.domain.Page.empty();
    }

    public com.shopnow.dto.ReviewDTO addReview(Long productId, Long userId, com.shopnow.dto.ReviewDTO dto) {
        // stub
        return null;
    }

    public void deleteReview(Long reviewId, Long userId) {
        // stub
    }
}
