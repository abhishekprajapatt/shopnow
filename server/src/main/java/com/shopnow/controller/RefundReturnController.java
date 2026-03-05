package com.shopnow.controller;

import com.shopnow.dto.response.ApiResponse;
import com.shopnow.entity.RefundReturn;
import com.shopnow.service.RefundReturnService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/returns")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RefundReturnController {
    private final RefundReturnService refundReturnService;

    @GetMapping("/{returnId}")
    public ResponseEntity<ApiResponse<RefundReturn>> getReturn(@PathVariable Long returnId) {
        RefundReturn refundReturn = refundReturnService.getReturnById(returnId);
        return ResponseEntity.ok(new ApiResponse<>(refundReturn, "Return fetched successfully", true));
    }

    @PostMapping("/{returnId}/approve")
    public ResponseEntity<ApiResponse<RefundReturn>> approveReturn(@PathVariable Long returnId,
            @RequestParam String comments) {
        RefundReturn refundReturn = refundReturnService.approveReturn(returnId, comments);
        return ResponseEntity.ok(new ApiResponse<>(refundReturn, "Return approved successfully", true));
    }

    @PostMapping("/{returnId}/reject")
    public ResponseEntity<ApiResponse<RefundReturn>> rejectReturn(@PathVariable Long returnId,
            @RequestParam String reason) {
        RefundReturn refundReturn = refundReturnService.rejectReturn(returnId, reason);
        return ResponseEntity.ok(new ApiResponse<>(refundReturn, "Return rejected successfully", true));
    }

    @PostMapping("/{returnId}/process-refund")
    public ResponseEntity<ApiResponse<RefundReturn>> processRefund(@PathVariable Long returnId) {
        RefundReturn refundReturn = refundReturnService.processRefund(returnId);
        return ResponseEntity.ok(new ApiResponse<>(refundReturn, "Refund processed successfully", true));
    }

    @GetMapping("/user")
    public ResponseEntity<ApiResponse<Page<RefundReturn>>> getUserReturns(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<RefundReturn> returns = refundReturnService.getUserReturns(1L, PageRequest.of(page, size));
        return ResponseEntity.ok(new ApiResponse<>(returns, "User returns fetched", true));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<Page<RefundReturn>>> getReturnsByStatus(@PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<RefundReturn> returns = refundReturnService.getReturnsByStatus(status, PageRequest.of(page, size));
        return ResponseEntity.ok(new ApiResponse<>(returns, "Returns fetched by status", true));
    }
}
