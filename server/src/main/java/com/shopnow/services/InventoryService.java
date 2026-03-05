package com.shopnow.service;

import com.shopnow.entity.Product;
import com.shopnow.exception.ResourceNotFoundException;
import com.shopnow.exception.ErrorCodes;
import com.shopnow.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class InventoryService {

    private final ProductRepository productRepository;
    private final NotificationService notificationService;

    @Value("${inventory.low-stock-threshold:10}")
    private Integer lowStockThreshold;

    @Value("${inventory.reorder-quantity:50}")
    private Integer reorderQuantity;

    /**
     * Get low stock products that need reordering
     */
    @Cacheable(value = "low_stock_products", key = "'low_stock'")
    public List<Product> getLowStockProducts() {
        log.info("Fetching low stock products (threshold: {})", lowStockThreshold);
        return productRepository.findAll().stream()
                .filter(p -> p.getStock() <= lowStockThreshold && p.getIsActive())
                .sorted(Comparator.comparingInt(Product::getStock))
                .collect(Collectors.toList());
    }

    /**
     * Get out of stock products
     */
    @Cacheable(value = "out_of_stock_products", key = "'out_of_stock'")
    public List<Product> getOutOfStockProducts() {
        log.info("Fetching out of stock products");
        return productRepository.findAll().stream()
                .filter(p -> p.getStock() == 0 && p.getIsActive())
                .collect(Collectors.toList());
    }

    /**
     * Update inventory after order
     */
    @CacheEvict(value = { "low_stock_products", "out_of_stock_products" }, allEntries = true)
    public void updateInventoryAfterOrder(Long productId, Integer quantity) {
        log.info("Updating inventory for product: {} with quantity: {}", productId, quantity);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCodes.PRODUCT_NOT_FOUND, "Product not found"));

        Integer currentStock = product.getStock();
        if (currentStock < quantity) {
            log.warn("Insufficient stock for product: {}", productId);
            throw new RuntimeException("Insufficient stock available");
        }

        product.setStock(currentStock - quantity);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.save(product);

        // Check if stock is now low
        if (product.getStock() <= lowStockThreshold) {
            notifyLowStock(product);
        }

        log.info("Inventory updated successfully. New stock: {}", product.getStock());
    }

    /**
     * Restore inventory after order cancellation
     */
    @CacheEvict(value = { "low_stock_products", "out_of_stock_products" }, allEntries = true)
    public void restoreInventoryAfterCancellation(Long productId, Integer quantity) {
        log.info("Restoring inventory for product: {} with quantity: {}", productId, quantity);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCodes.PRODUCT_NOT_FOUND, "Product not found"));

        product.setStock(product.getStock() + quantity);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.save(product);

        log.info("Inventory restored. New stock: {}", product.getStock());
    }

    /**
     * Batch update inventory
     */
    @CacheEvict(value = { "low_stock_products", "out_of_stock_products" }, allEntries = true)
    public void batchUpdateInventory(Map<Long, Integer> inventoryUpdates) {
        log.info("Batch updating inventory for {} products", inventoryUpdates.size());

        inventoryUpdates.forEach((productId, quantity) -> {
            try {
                Product product = productRepository.findById(productId).orElse(null);
                if (product != null) {
                    product.setStock(quantity);
                    product.setUpdatedAt(LocalDateTime.now());
                    productRepository.save(product);
                }
            } catch (Exception e) {
                log.error("Error updating inventory for product: {}", productId, e);
            }
        });

        log.info("Batch inventory update completed");
    }

    /**
     * Get inventory forecast based on sales velocity
     */
    @Cacheable(value = "inventory_forecast", key = "'forecast'")
    public Map<Long, Integer> getInventoryForecast() {
        log.info("Calculating inventory forecast");

        Map<Long, Integer> forecast = new HashMap<>();

        productRepository.findAll().forEach(product -> {
            // Calculate daily sales rate
            double dailySalesRate = calculateDailySalesRate(product);

            // Calculate days until out of stock
            int daysUntilOutOfStock = (int) (product.getStock() / Math.max(dailySalesRate, 1.0));

            // If less than 30 days, it needs reordering
            if (daysUntilOutOfStock < 30) {
                forecast.put(product.getId(), product.getStock());
            }
        });

        return forecast;
    }

    /**
     * Generate reorder recommendations
     */
    public List<Map<String, Object>> getReorderRecommendations() {
        log.info("Generating reorder recommendations");

        return getLowStockProducts().stream()
                .map(product -> {
                    Map<String, Object> recommendation = new HashMap<>();
                    recommendation.put("productId", product.getId());
                    recommendation.put("productName", product.getName());
                    recommendation.put("currentStock", product.getStock());
                    recommendation.put("recommendedOrderQuantity", reorderQuantity);
                    recommendation.put("urgency", product.getStock() == 0 ? "CRITICAL" : "HIGH");
                    recommendation.put("estimeatedReorderCost", product.getPrice().doubleValue() * reorderQuantity);
                    return recommendation;
                })
                .collect(Collectors.toList());
    }

    /**
     * Track inventory movements
     */
    public List<Product> getTrendingProducts(int limit) {
        log.info("Fetching trending products for inventory, limit: {}", limit);
        return productRepository.findAll().stream()
                .filter(Product::getIsActive)
                .sorted(Comparator.comparingLong(Product::getTotalSales).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    public Map<String, Object> getInventoryAnalytics() {
        log.info("Generating inventory analytics");

        Map<String, Object> analytics = new HashMap<>();

        List<Product> allProducts = productRepository.findAll().stream()
                .filter(Product::getIsActive)
                .collect(Collectors.toList());

        // Total inventory value
        double totalInventoryValue = allProducts.stream()
                .mapToDouble(p -> p.getPrice().doubleValue() * p.getStock())
                .sum();
        analytics.put("totalInventoryValue", totalInventoryValue);

        // Inventory turnover
        double totalSales = allProducts.stream()
                .mapToLong(Product::getTotalSales)
                .sum();
        double avgStock = allProducts.stream()
                .mapToInt(Product::getStock)
                .average()
                .orElse(0);
        double inventoryTurnover = avgStock > 0 ? totalSales / avgStock : 0;
        analytics.put("inventoryTurnover", inventoryTurnover);

        // Stock status distribution
        Map<String, Long> stockStatus = new HashMap<>();
        stockStatus.put("inStock", allProducts.stream().filter(p -> p.getStock() > lowStockThreshold).count());
        stockStatus.put("lowStock",
                allProducts.stream().filter(p -> p.getStock() > 0 && p.getStock() <= lowStockThreshold).count());
        stockStatus.put("outOfStock", allProducts.stream().filter(p -> p.getStock() == 0).count());
        analytics.put("stockStatus", stockStatus);

        // Fast moving products
        List<Map<String, Object>> fastMoving = allProducts.stream()
                .filter(p -> calculateDailySalesRate(p) > 5)
                .map(p -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("productId", p.getId());
                    item.put("productName", p.getName());
                    item.put("dailySalesRate", calculateDailySalesRate(p));
                    item.put("currentStock", p.getStock());
                    return item;
                })
                .limit(10)
                .collect(Collectors.toList());
        analytics.put("fastMovingProducts", fastMoving);

        // Slow moving products
        List<Map<String, Object>> slowMoving = allProducts.stream()
                .filter(p -> calculateDailySalesRate(p) < 1)
                .map(p -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("productId", p.getId());
                    item.put("productName", p.getName());
                    item.put("dailySalesRate", calculateDailySalesRate(p));
                    item.put("currentStock", p.getStock());
                    item.put("daysOfStockAvailable", (int) (p.getStock() / Math.max(calculateDailySalesRate(p), 0.1)));
                    return item;
                })
                .limit(10)
                .collect(Collectors.toList());
        analytics.put("slowMovingProducts", slowMoving);

        return analytics;
    }

    /**
     * Reserve inventory for ongoing orders
     */
    @Transactional
    public boolean reserveInventory(Long productId, Integer quantity) {
        log.info("Reserving inventory for product: {} quantity: {}", productId, quantity);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCodes.PRODUCT_NOT_FOUND, "Product not found"));

        if (product.getStock() < quantity) {
            log.warn("Insufficient stock to reserve for product: {}", productId);
            return false;
        }

        // Reserve stock (can be tracked separately if needed)
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);

        log.info("Inventory reserved successfully");
        return true;
    }

    /**
     * Release reserved inventory
     */
    @Transactional
    public void releaseReservedInventory(Long productId, Integer quantity) {
        log.info("Releasing reserved inventory for product: {} quantity: {}", productId, quantity);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        ErrorCodes.PRODUCT_NOT_FOUND, "Product not found"));

        product.setStock(product.getStock() + quantity);
        productRepository.save(product);

        log.info("Reserved inventory released");
    }

    // ==================== Private Helper Methods ====================

    private void notifyLowStock(Product product) {
        try {
            log.warn("Notifying seller about low stock for product: {}", product.getId());
            String message = String.format(
                    "Low stock alert for %s. Current stock: %d. Reorder quantity: %d",
                    product.getName(), product.getStock(), reorderQuantity);

            notificationService.notifySeller(
                    product.getSeller().getId(),
                    "Low Stock Alert",
                    message);
        } catch (Exception e) {
            log.error("Error sending low stock notification: {}", e.getMessage());
        }
    }

    private double calculateDailySalesRate(Product product) {
        // This can be calculated based on historical sales data
        // For now, using a simple formula based on total sales
        if (product.getTotalSales() == 0) {
            return 0.0;
        }
        // Assuming products exist for approximately 30 days on average
        return product.getTotalSales() / 30.0;
    }
}
