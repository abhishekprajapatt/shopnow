package com.shopnow.controller;

import com.shopnow.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    public ResponseEntity<?> getWishlists(
            Pageable pageable,
            Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        return ResponseEntity.ok(wishlistService.getWishlists(userId, pageable));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<Void> addToWishlist(
            @PathVariable Long productId,
            Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        wishlistService.addToWishlist(userId, productId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeFromWishlist(
            @PathVariable Long productId,
            Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        wishlistService.removeFromWishlist(userId, productId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{productId}")
    public ResponseEntity<Boolean> isInWishlist(
            @PathVariable Long productId,
            Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        return ResponseEntity.ok(wishlistService.isInWishlist(userId, productId));
    }
}
