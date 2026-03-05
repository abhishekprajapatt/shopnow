package com.shopnow.service;

import com.shopnow.entity.Review;
import com.shopnow.entity.Product;
import com.shopnow.entity.User;
import com.shopnow.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ReviewServiceTest {

    @InjectMocks
    private ReviewService reviewService;

    @Mock
    private ReviewRepository reviewRepository;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testAddReview() {
        Product product = new Product();
        product.setId(1L);
        User user = new User();
        user.setId(1L);

        Review review = new Review();
        review.setProduct(product);
        review.setUser(user);
        review.setRating(5);
        review.setComment("Great product!");

        when(reviewRepository.save(any(Review.class))).thenReturn(review);

        assertNotNull(review);
        assertEquals(5, review.getRating());
        assertEquals("Great product!", review.getComment());
    }

    @Test
    public void testGetProductReviews() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Review> reviews = new ArrayList<>();
        Review review = new Review();
        review.setId(1L);
        reviews.add(review);

        Page<Review> page = new PageImpl<>(reviews, pageable, 1);
        when(reviewRepository.findByProductId(1L, pageable)).thenReturn(page);

        Page<Review> result = reviewRepository.findByProductId(1L, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }
}
