package com.shopnow.service;

import com.shopnow.dto.NotificationDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RealTimeNotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationService notificationService;

    // Track active WebSocket connections per user
    private final Map<Long, Set<String>> userSessions = new ConcurrentHashMap<>();

    /**
     * Notify specific user in real-time
     */
    public void notifyUser(Long userId, NotificationDTO notification) {
        log.info("Sending real-time notification to user: {}", userId);

        if (userSessions.containsKey(userId) && !userSessions.get(userId).isEmpty()) {
            try {
                messagingTemplate.convertAndSendToUser(
                        userId.toString(),
                        "/queue/notifications",
                        notification);
                log.debug("Real-time notification sent to user: {}", userId);
            } catch (Exception e) {
                log.error("Error sending real-time notification: {}", e.getMessage());
            }
        }

        // Also save to database for persistence
        try {
            notificationService.saveNotification(userId, notification);
        } catch (Exception e) {
            log.error("Error saving notification to database: {}", e.getMessage());
        }
    }

    /**
     * Broadcast notification to multiple users
     */
    public void broadcastNotification(Set<Long> userIds, NotificationDTO notification) {
        log.info("Broadcasting notification to {} users", userIds.size());

        userIds.forEach(userId -> notifyUser(userId, notification));
    }

    /**
     * Notify all connected users (admin broadcast)
     */
    public void broadcastToAll(NotificationDTO notification) {
        log.info("Broadcasting notification to all connected users");

        try {
            messagingTemplate.convertAndSend(
                    "/topic/global-notifications",
                    notification);
        } catch (Exception e) {
            log.error("Error broadcasting to all users: {}", e.getMessage());
        }
    }

    /**
     * Send order status update notification
     */
    public void notifyOrderStatusUpdate(Long userId, Long orderId, String status, String message) {
        log.info("Notifying order status update - Order: {}, Status: {}", orderId, status);

        NotificationDTO notification = NotificationDTO.builder()
                .type("ORDER_STATUS_UPDATE")
                .title("Order Status Updated")
                .message(message)
                .orderId(orderId)
                .status(status)
                .timestamp(LocalDateTime.now())
                .read(false)
                .priority("MEDIUM")
                .build();

        notifyUser(userId, notification);
    }

    /**
     * Send payment status notification
     */
    public void notifyPaymentStatus(Long userId, Long paymentId, String status, String message) {
        log.info("Notifying payment status - Payment: {}, Status: {}", paymentId, status);

        NotificationDTO notification = NotificationDTO.builder()
                .type("PAYMENT_STATUS")
                .title("Payment " + status)
                .message(message)
                .paymentId(paymentId)
                .status(status)
                .timestamp(LocalDateTime.now())
                .read(false)
                .priority("HIGH")
                .build();

        notifyUser(userId, notification);
    }

    /**
     * Send shipment tracking update
     */
    public void notifyShipmentUpdate(Long userId, Long shipmentId, String trackingNumber, String status,
            String message) {
        log.info("Notifying shipment update - Shipment: {}, Status: {}", shipmentId, status);

        NotificationDTO notification = NotificationDTO.builder()
                .type("SHIPMENT_UPDATE")
                .title("Shipment " + status)
                .message(message)
                .shipmentId(shipmentId)
                .trackingNumber(trackingNumber)
                .status(status)
                .timestamp(LocalDateTime.now())
                .read(false)
                .priority("MEDIUM")
                .build();

        notifyUser(userId, notification);
    }

    /**
     * Send inventory alert
     */
    public void notifyInventoryAlert(Long sellerId, String productName, String message) {
        log.info("Notifying inventory alert for seller: {} - Product: {}", sellerId, productName);

        NotificationDTO notification = NotificationDTO.builder()
                .type("INVENTORY_ALERT")
                .title("Inventory Alert: " + productName)
                .message(message)
                .timestamp(LocalDateTime.now())
                .read(false)
                .priority("HIGH")
                .build();

        notifyUser(sellerId, notification);
    }

    /**
     * Send promotional notification
     */
    public void sendPromotionalNotification(Long userId, String title, String message, String promoCode,
            double discount) {
        log.info("Sending promotional notification to user: {}", userId);

        NotificationDTO notification = NotificationDTO.builder()
                .type("PROMOTIONAL")
                .title(title)
                .message(message)
                .promoCode(promoCode)
                .discount(discount)
                .timestamp(LocalDateTime.now())
                .read(false)
                .priority("LOW")
                .build();

        notifyUser(userId, notification);
    }

    /**
     * Send review request notification
     */
    public void notifyReviewRequest(Long userId, Long productId, String productName) {
        log.info("Sending review request to user: {} for product: {}", userId, productName);

        NotificationDTO notification = NotificationDTO.builder()
                .type("REVIEW_REQUEST")
                .title("Please Review: " + productName)
                .message("We'd love to hear your feedback about your recent purchase!")
                .productId(productId)
                .timestamp(LocalDateTime.now())
                .read(false)
                .priority("LOW")
                .build();

        notifyUser(userId, notification);
    }

    /**
     * Send seller communication notification
     */
    public void notifySellerMessage(Long userId, Long sellerId, String sellerName, String message) {
        log.info("Notifying seller message to user: {}", userId);

        NotificationDTO notification = NotificationDTO.builder()
                .type("SELLER_MESSAGE")
                .title("Message from " + sellerName)
                .message(message)
                .senderId(sellerId)
                .timestamp(LocalDateTime.now())
                .read(false)
                .priority("MEDIUM")
                .build();

        notifyUser(userId, notification);
    }

    /**
     * Register user WebSocket session
     */
    public void registerUserSession(Long userId, String sessionId) {
        log.info("Registering WebSocket session for user: {} - Session: {}", userId, sessionId);

        userSessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet())
                .add(sessionId);
    }

    /**
     * Unregister user WebSocket session
     */
    public void unregisterUserSession(Long userId, String sessionId) {
        log.info("Unregistering WebSocket session for user: {} - Session: {}", userId, sessionId);

        if (userSessions.containsKey(userId)) {
            userSessions.get(userId).remove(sessionId);
            if (userSessions.get(userId).isEmpty()) {
                userSessions.remove(userId);
            }
        }
    }

    /**
     * Check if user is online
     */
    public boolean isUserOnline(Long userId) {
        return userSessions.containsKey(userId) && !userSessions.get(userId).isEmpty();
    }

    /**
     * Get online user count
     */
    public int getOnlineUserCount() {
        return userSessions.size();
    }

    /**
     * Send typing indicator
     */
    public void sendTypingIndicator(Long userId, String senderName) {
        log.debug("Sending typing indicator for user: {}", userId);

        Map<String, Object> typing = new HashMap<>();
        typing.put("type", "TYPING");
        typing.put("senderName", senderName);
        typing.put("timestamp", LocalDateTime.now());

        try {
            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    "/queue/typing",
                    typing);
        } catch (Exception e) {
            log.error("Error sending typing indicator: {}", e.getMessage());
        }
    }

    /**
     * Send live price update
     */
    public void broadcastPriceUpdate(Long productId, double newPrice, double oldPrice) {
        log.debug("Broadcasting price update for product: {}", productId);

        Map<String, Object> priceUpdate = new HashMap<>();
        priceUpdate.put("type", "PRICE_UPDATE");
        priceUpdate.put("productId", productId);
        priceUpdate.put("newPrice", newPrice);
        priceUpdate.put("oldPrice", oldPrice);
        priceUpdate.put("timestamp", LocalDateTime.now());

        try {
            messagingTemplate.convertAndSend(
                    "/topic/price-updates",
                    priceUpdate);
        } catch (Exception e) {
            log.error("Error broadcasting price update: {}", e.getMessage());
        }
    }

    /**
     * Send live inventory update
     */
    public void broadcastInventoryUpdate(Long productId, int newStock) {
        log.debug("Broadcasting inventory update for product: {}", productId);

        Map<String, Object> inventoryUpdate = new HashMap<>();
        inventoryUpdate.put("type", "INVENTORY_UPDATE");
        inventoryUpdate.put("productId", productId);
        inventoryUpdate.put("newStock", newStock);
        inventoryUpdate.put("timestamp", LocalDateTime.now());

        try {
            messagingTemplate.convertAndSend(
                    "/topic/inventory-updates",
                    inventoryUpdate);
        } catch (Exception e) {
            log.error("Error broadcasting inventory update: {}", e.getMessage());
        }
    }

    /**
     * Send live rating update
     */
    public void broadcastRatingUpdate(Long productId, double newRating, int totalReviews) {
        log.debug("Broadcasting rating update for product: {}", productId);

        Map<String, Object> ratingUpdate = new HashMap<>();
        ratingUpdate.put("type", "RATING_UPDATE");
        ratingUpdate.put("productId", productId);
        ratingUpdate.put("newRating", newRating);
        ratingUpdate.put("totalReviews", totalReviews);
        ratingUpdate.put("timestamp", LocalDateTime.now());

        try {
            messagingTemplate.convertAndSend(
                    "/topic/rating-updates",
                    ratingUpdate);
        } catch (Exception e) {
            log.error("Error broadcasting rating update: {}", e.getMessage());
        }
    }
}
