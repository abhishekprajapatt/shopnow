package com.shopnow.controller;

import com.shopnow.dto.ShipmentDTO;
import com.shopnow.dto.request.ShipmentRequest;
import com.shopnow.service.ShipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/shipments")
@CrossOrigin(origins = "*")
public class ShipmentController {
    @Autowired
    private ShipmentService shipmentService;

    @PostMapping
    public ResponseEntity<ShipmentDTO> createShipment(@RequestBody ShipmentRequest request) {
        ShipmentDTO shipment = shipmentService.createShipment(request);
        if (shipment != null) {
            return ResponseEntity.status(HttpStatus.CREATED).body(shipment);
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShipmentDTO> getShipmentById(@PathVariable Long id) {
        ShipmentDTO shipment = shipmentService.getShipmentById(id);
        if (shipment != null) {
            return ResponseEntity.ok(shipment);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<ShipmentDTO> getShipmentByTrackingNumber(@PathVariable String trackingNumber) {
        ShipmentDTO shipment = shipmentService.getShipmentByTrackingNumber(trackingNumber);
        if (shipment != null) {
            return ResponseEntity.ok(shipment);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<List<ShipmentDTO>> getAllShipments() {
        List<ShipmentDTO> shipments = shipmentService.getAllShipments();
        return ResponseEntity.ok(shipments);
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<ShipmentDTO>> getShipmentsByOrderId(@PathVariable Long orderId) {
        List<ShipmentDTO> shipments = shipmentService.getShipmentsByOrderId(orderId);
        return ResponseEntity.ok(shipments);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ShipmentDTO>> getShipmentsByStatus(@PathVariable String status) {
        List<ShipmentDTO> shipments = shipmentService.getShipmentsByStatus(status);
        return ResponseEntity.ok(shipments);
    }

    @GetMapping("/carrier/{carrier}")
    public ResponseEntity<List<ShipmentDTO>> getShipmentsByCarrier(@PathVariable String carrier) {
        List<ShipmentDTO> shipments = shipmentService.getShipmentsByCarrier(carrier);
        return ResponseEntity.ok(shipments);
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<ShipmentDTO>> getShipmentsByDriverId(@PathVariable String driverId) {
        List<ShipmentDTO> shipments = shipmentService.getShipmentsByDriverId(driverId);
        return ResponseEntity.ok(shipments);
    }

    @PutMapping("/{id}/status/{status}")
    public ResponseEntity<ShipmentDTO> updateShipmentStatus(@PathVariable Long id, @PathVariable String status) {
        ShipmentDTO shipment = shipmentService.updateShipmentStatus(id, status);
        if (shipment != null) {
            return ResponseEntity.ok(shipment);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShipment(@PathVariable Long id) {
        shipmentService.deleteShipment(id);
        return ResponseEntity.noContent().build();
    }
}