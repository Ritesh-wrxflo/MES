package com.mes.digitalfactory.repository;

import com.mes.digitalfactory.entity.ShopOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Primary data access layer for ShopOrder.
 * Hibernate automatically enforces tenant isolation via @TenantId annotation.
 */
@Repository
public interface ShopOrderRepository extends JpaRepository<ShopOrder, Long> {

    // Hibernate automatically adds: WHERE tenant_id = :currentTenantId
    Optional<ShopOrder> findByOrderNumber(String orderNumber);

    List<ShopOrder> findByStatus(String status);

    Page<ShopOrder> findAll(Pageable pageable);

    @Query("SELECT s FROM ShopOrder s WHERE s.status = :status AND s.scheduledStartDate BETWEEN :startDate AND :endDate")
    List<ShopOrder> findByStatusAndDateRange(@Param("status") String status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT s FROM ShopOrder s WHERE s.priority >= :minPriority ORDER BY s.priority DESC")
    List<ShopOrder> findHighPriorityOrders(@Param("minPriority") Integer minPriority);
}
