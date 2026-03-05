package com.shopnow.controller;

import com.shopnow.dto.response.ApiResponse;
import com.shopnow.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<String>> createOrder(@Valid @RequestBody String request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<String>(null, "Order created", true, "success"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<String>(null, "Order retrieved", true, "data"));
    }

    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<ApiResponse<String>> getOrderByOrderNumber(@PathVariable String orderNumber) {
        return ResponseEntity.ok(new ApiResponse<String>(null, "Order found", true, "data"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<String>> getAllOrders() {
        return ResponseEntity.ok(new ApiResponse<String>(null, "All orders", true, "list"));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<String>> getOrdersByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(new ApiResponse<String>(null, "Customer orders", true, "list"));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<String>> getOrdersByStatus(@PathVariable String status) {
        return ResponseEntity.ok(new ApiResponse<String>(null, "Orders by status", true, "list"));
    }

    @PutMapping("/{id}/status/{status}")
    public ResponseEntity<ApiResponse<String>> updateOrderStatus(@PathVariable Long id, @PathVariable String status) {
        return ResponseEntity.ok(new ApiResponse<String>(null, "Order status updated", true, "success"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
