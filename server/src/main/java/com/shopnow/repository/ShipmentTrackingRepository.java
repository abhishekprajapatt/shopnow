package com.shopnow.repository;

import com.shopnow.entity.ShipmentTracking;
import com.shopnow.entity.TrackingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ShipmentTrackingRepository extends JpaRepository<ShipmentTracking, Long> {
    List<ShipmentTracking> findByShipmentId(Long shipmentId);

    List<ShipmentTracking> findByShipmentIdOrderByTimestampDesc(Long shipmentId);

    List<ShipmentTracking> findByStatus(TrackingStatus status);
}