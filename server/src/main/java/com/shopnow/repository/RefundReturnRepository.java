package com.shopnow.repository;

import com.shopnow.entity.RefundReturn;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RefundReturnRepository extends JpaRepository<RefundReturn, Long> {
    Optional<RefundReturn> findByReturnNumber(String returnNumber);

    Page<RefundReturn> findByUserId(Long userId, Pageable pageable);

    Page<RefundReturn> findByStatus(String status, Pageable pageable);

    Page<RefundReturn> findByOrderId(Long orderId, Pageable pageable);
}
