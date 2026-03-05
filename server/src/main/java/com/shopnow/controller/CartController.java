package com.shopnow.controller;

import com.shopnow.dto.CartDTO;
import com.shopnow.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartDTO> getCart(Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        return ResponseEntity.ok(cartService.getCart(userId));
    }

    @PostMapping("/add")
    public ResponseEntity<CartDTO> addToCart(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") Integer quantity,
            Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        return ResponseEntity.status(HttpStatus.CREATED).body(cartService.addToCart(userId, productId, quantity));
    }

    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<CartDTO> removeFromCart(
            @PathVariable Long cartItemId,
            Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        return ResponseEntity.ok(cartService.removeFromCart(userId, cartItemId));
    }

    @PutMapping("/{cartItemId}")
    public ResponseEntity<CartDTO> updateCartItem(
            @PathVariable Long cartItemId,
            @RequestParam Integer quantity,
            Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        return ResponseEntity.ok(cartService.updateCartItem(userId, cartItemId, quantity));
    }

    @DeleteMapping("/clear")
    public ResponseEntity<CartDTO> clearCart(Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        return ResponseEntity.ok(cartService.clearCart(userId));
    }
}
