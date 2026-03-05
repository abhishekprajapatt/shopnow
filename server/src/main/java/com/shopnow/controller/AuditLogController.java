package com.shopnow.controller;

import com.shopnow.dto.response.ApiResponse;
import com.shopnow.entity.AuditLog;
import com.shopnow.service.AuditLogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
@Tag(name = "Audit Logs", description = "Audit logging endpoints for admin")
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getUserAuditLogs(@PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AuditLog> logs = auditLogService.findByUserId(userId, pageable);
        return ResponseEntity.ok(new ApiResponse<>(logs, "User audit logs fetched", true));
    }

    @GetMapping("/entity-type/{entityType}")
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getAuditLogsByEntityType(@PathVariable String entityType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AuditLog> logs = auditLogService.findByEntityType(entityType, pageable);
        return ResponseEntity.ok(new ApiResponse<>(logs, "Audit logs by entity type fetched", true));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getAuditLogsByUserAndEntity(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String entityType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AuditLog> logs;

        if (userId != null && entityType != null) {
            logs = auditLogService.findByUserIdAndEntityType(userId, entityType, pageable);
        } else if (userId != null) {
            logs = auditLogService.findByUserId(userId, pageable);
        } else if (entityType != null) {
            logs = auditLogService.findByEntityType(entityType, pageable);
        } else {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(null, "Provide userId or entityType", false));
        }

        return ResponseEntity.ok(new ApiResponse<>(logs, "Audit logs fetched", true));
    }
}
