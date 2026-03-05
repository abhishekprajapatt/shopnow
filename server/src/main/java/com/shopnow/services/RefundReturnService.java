package com.shopnow.service;

import com.shopnow.entity.RefundReturn;
import com.shopnow.entity.Order;
import com.shopnow.entity.User;
import com.shopnow.repository.RefundReturnRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class RefundReturnService {
    private final RefundReturnRepository refundReturnRepository;

    public RefundReturn initiateReturn(Order order, User user, String reason, String description) {
        RefundReturn refundReturn = new RefundReturn();
        refundReturn.setReturnNumber("RET-" + System.currentTimeMillis());
        refundReturn.setOrder(order);
        refundReturn.setUser(user);
        refundReturn.setReason(reason);
        refundReturn.setDescription(description);
        refundReturn.setStatus("INITIATED");
        refundReturn.setRequestedDate(LocalDateTime.now());
        refundReturn.setRefundAmount(order.getTotalPrice());
        refundReturn.setRefundMethod("ORIGINAL_PAYMENT");
        return refundReturnRepository.save(refundReturn);
    }

    public RefundReturn approveReturn(Long returnId, String comments) {
        RefundReturn refundReturn = refundReturnRepository.findById(returnId)
                .orElseThrow(() -> new RuntimeException("Return not found"));
        refundReturn.setStatus("APPROVED");
        refundReturn.setApprovalDate(LocalDateTime.now());
        refundReturn.setApprovalComments(comments);
        return refundReturnRepository.save(refundReturn);
    }

    public RefundReturn rejectReturn(Long returnId, String reason) {
        RefundReturn refundReturn = refundReturnRepository.findById(returnId)
                .orElseThrow(() -> new RuntimeException("Return not found"));
        refundReturn.setStatus("REJECTED");
        refundReturn.setApprovalComments(reason);
        return refundReturnRepository.save(refundReturn);
    }

    public RefundReturn processRefund(Long returnId) {
        RefundReturn refundReturn = refundReturnRepository.findById(returnId)
                .orElseThrow(() -> new RuntimeException("Return not found"));
        refundReturn.setStatus("REFUNDED");
        refundReturn.setRefundDate(LocalDateTime.now());
        return refundReturnRepository.save(refundReturn);
    }

    public Page<RefundReturn> getUserReturns(Long userId, Pageable pageable) {
        return refundReturnRepository.findByUserId(userId, pageable);
    }

    public Page<RefundReturn> getReturnsByStatus(String status, Pageable pageable) {
        return refundReturnRepository.findByStatus(status, pageable);
    }

    public RefundReturn getReturnById(Long returnId) {
        return refundReturnRepository.findById(returnId).orElseThrow(() -> new RuntimeException("Return not found"));
    }
}
