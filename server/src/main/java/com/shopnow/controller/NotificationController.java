package com.shopnow.controller;

import com.shopnow.dto.response.ApiResponse;
import com.shopnow.entity.Notification;
import com.shopnow.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<Notification>>> getNotifications(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Notification> notifications = notificationService.getUserNotifications(1L, PageRequest.of(page, size));
        return ResponseEntity.ok(new ApiResponse<>(notifications, "Notifications fetched", true));
    }

    @GetMapping("/unread")
    public ResponseEntity<ApiResponse<Page<Notification>>> getUnreadNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Notification> notifications = notificationService.getUnreadNotifications(1L, PageRequest.of(page, size));
        return ResponseEntity.ok(new ApiResponse<>(notifications, "Unread notifications fetched", true));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount() {
        Long count = notificationService.getUnreadCount(1L);
        return ResponseEntity.ok(new ApiResponse<>(count, "Unread count fetched", true));
    }

    @PostMapping("/{notificationId}/mark-read")
    public ResponseEntity<ApiResponse<Notification>> markNotificationAsRead(@PathVariable Long notificationId) {
        Notification notification = notificationService.markAsRead(notificationId);
        return ResponseEntity.ok(new ApiResponse<>(notification, "Notification marked as read", true));
    }

    @PostMapping("/mark-all-read")
    public ResponseEntity<ApiResponse<String>> markAllAsRead() {
        notificationService.markAllAsRead(1L);
        return ResponseEntity.ok(new ApiResponse<>(null, "All notifications marked as read", true));
    }

    @DeleteMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<String>> deleteNotification(@PathVariable Long notificationId) {
        notificationService.deleteNotification(notificationId);
        return ResponseEntity.ok(new ApiResponse<>(null, "Notification deleted", true));
    }
}
