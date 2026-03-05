package com.shopnow.repository;

import com.shopnow.entity.Coupon;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {
    Optional<Coupon> findByCode(String code);

    Page<Coupon> findByIsActive(Boolean isActive, Pageable pageable);

    Page<Coupon> findByStatus(String status, Pageable pageable);
}
