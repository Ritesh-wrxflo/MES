package com.mes.logistics.controller;

import com.mes.logistics.entity.Delivery;
import com.mes.logistics.entity.DeliveryStatus;
import com.mes.logistics.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/logistics/deliveries")
@RequiredArgsConstructor
public class DeliveryController {
    private final DeliveryRepository deliveryRepository;

    @GetMapping
    public Page<Delivery> getAllDeliveries(Pageable pageable) {
        return deliveryRepository.findAll(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Delivery> getDeliveryById(@PathVariable Long id) {
        return deliveryRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<Delivery> trackDelivery(@PathVariable String trackingNumber) {
        return deliveryRepository.findByTrackingNumber(trackingNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Delivery createDelivery(@RequestBody Delivery delivery) {
        delivery.setStatus(DeliveryStatus.PENDING);
        return deliveryRepository.save(delivery);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Delivery> updateDeliveryStatus(@PathVariable Long id,
            @RequestParam DeliveryStatus status) {
        return deliveryRepository.findById(id)
                .map(delivery -> {
                    delivery.setStatus(status);
                    if (status == DeliveryStatus.DELIVERED) {
                        delivery.setActualDeliveryDate(LocalDateTime.now());
                    }
                    return ResponseEntity.ok(deliveryRepository.save(delivery));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
