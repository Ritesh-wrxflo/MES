package com.mes.logistics.repository;

import com.mes.logistics.entity.Delivery;
import com.mes.logistics.entity.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    Optional<Delivery> findByTrackingNumber(String trackingNumber);

    List<Delivery> findByStatus(DeliveryStatus status);

    List<Delivery> findByCarrier(String carrier);

    @Query("SELECT d FROM Delivery d WHERE d.estimatedDeliveryDate BETWEEN :startDate AND :endDate")
    List<Delivery> findDeliveriesByDateRange(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
