package com.shopnow.repository;

import com.shopnow.entity.Shipment;
import com.shopnow.entity.ShipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    Optional<Shipment> findByTrackingNumber(String trackingNumber);

    List<Shipment> findByOrderId(Long orderId);

    List<Shipment> findByStatus(ShipmentStatus status);

    List<Shipment> findByCarrier(String carrier);

    List<Shipment> findByDriverId(String driverId);
}