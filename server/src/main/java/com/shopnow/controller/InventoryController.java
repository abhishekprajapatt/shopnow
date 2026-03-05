package com.shopnow.controller;

import com.shopnow.entity.Product;
import com.shopnow.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Inventory Management", description = "Advanced inventory management and analytics")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock products", description = "Get list of products with low inventory")
    public ResponseEntity<List<Product>> getLowStockProducts() {
        return ResponseEntity.ok(inventoryService.getLowStockProducts());
    }

    @GetMapping("/out-of-stock")
    @Operation(summary = "Get out of stock products", description = "Get list of out of stock products")
    public ResponseEntity<List<Product>> getOutOfStockProducts() {
        return ResponseEntity.ok(inventoryService.getOutOfStockProducts());
    }

    @PostMapping("/update/{productId}")
    @Operation(summary = "Update inventory after order", description = "Reduce inventory after order placement")
    public ResponseEntity<String> updateInventoryAfterOrder(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        inventoryService.updateInventoryAfterOrder(productId, quantity);
        return ResponseEntity.ok("Inventory updated successfully");
    }

    @PostMapping("/restore/{productId}")
    @Operation(summary = "Restore inventory", description = "Restore inventory after order cancellation")
    public ResponseEntity<String> restoreInventoryAfterCancellation(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        inventoryService.restoreInventoryAfterCancellation(productId, quantity);
        return ResponseEntity.ok("Inventory restored successfully");
    }

    @PostMapping("/batch-update")
    @Operation(summary = "Batch update inventory", description = "Update inventory for multiple products")
    public ResponseEntity<String> batchUpdateInventory(
            @RequestBody Map<Long, Integer> inventoryUpdates) {
        inventoryService.batchUpdateInventory(inventoryUpdates);
        return ResponseEntity.ok("Batch inventory update completed");
    }

    @GetMapping("/forecast")
    @Operation(summary = "Get inventory forecast", description = "Get forecast based on sales velocity")
    public ResponseEntity<Map<Long, Integer>> getInventoryForecast() {
        return ResponseEntity.ok(inventoryService.getInventoryForecast());
    }

    @GetMapping("/reorder-recommendations")
    @Operation(summary = "Get reorder recommendations", description = "Get list of products that need reordering")
    public ResponseEntity<List<Map<String, Object>>> getReorderRecommendations(
            Authentication authentication) {
        Long sellerId = (Long) authentication.getDetails();
        return ResponseEntity.ok(inventoryService.getReorderRecommendations());
    }

    @GetMapping("/analytics")
    @Operation(summary = "Get inventory analytics", description = "Get comprehensive inventory analytics and insights")
    public ResponseEntity<Map<String, Object>> getInventoryAnalytics() {
        return ResponseEntity.ok(inventoryService.getInventoryAnalytics());
    }

    @PostMapping("/reserve/{productId}")
    @Operation(summary = "Reserve inventory", description = "Reserve inventory for ongoing orders")
    public ResponseEntity<Boolean> reserveInventory(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        return ResponseEntity.ok(inventoryService.reserveInventory(productId, quantity));
    }

    @PostMapping("/release-reserved/{productId}")
    @Operation(summary = "Release reserved inventory", description = "Release previously reserved inventory")
    public ResponseEntity<String> releaseReservedInventory(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        inventoryService.releaseReservedInventory(productId, quantity);
        return ResponseEntity.ok("Reserved inventory released successfully");
    }
}
