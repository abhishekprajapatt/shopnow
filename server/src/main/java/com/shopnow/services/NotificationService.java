package com.shopnow.service;

import com.shopnow.entity.Notification;
import com.shopnow.entity.User;
import com.shopnow.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public Notification createNotification(User user, String title, String message, String type, String referenceType,
            Long referenceId) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setReferenceType(referenceType);
        notification.setReferenceId(referenceId);
        notification.setIsRead(false);
        return notificationRepository.save(notification);
    }

    public Notification markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setIsRead(true);
        notification.setReadAt(LocalDateTime.now());
        return notificationRepository.save(notification);
    }

    public void markAllAsRead(Long userId) {
        Page<Notification> unreadNotifications = notificationRepository.findByUserIdAndIsReadFalse(userId,
                org.springframework.data.domain.PageRequest.of(0, Integer.MAX_VALUE));
        unreadNotifications.forEach(n -> {
            n.setIsRead(true);
            n.setReadAt(LocalDateTime.now());
        });
        notificationRepository.saveAll(unreadNotifications.getContent());
    }

    public Page<Notification> getUserNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserId(userId, pageable);
    }

    public Page<Notification> getUnreadNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdAndIsReadFalse(userId, pageable);
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }

    // helpers for other services
    public Notification saveNotification(Long userId, com.shopnow.dto.NotificationDTO dto) {
        com.shopnow.entity.User user = new com.shopnow.entity.User();
        user.setId(userId);
        return createNotification(user, dto.getTitle(), dto.getMessage(), dto.getType(), dto.getReferenceType(),
                dto.getReferenceId());
    }

    public void notifySeller(Long sellerId, String title, String message) {
        com.shopnow.entity.User user = new com.shopnow.entity.User();
        user.setId(sellerId);
        createNotification(user, title, message, "INFO", null, null);
    }
}
