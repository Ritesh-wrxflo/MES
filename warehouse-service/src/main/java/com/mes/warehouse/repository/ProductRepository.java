package com.mes.warehouse.repository;

import com.mes.warehouse.entity.Product;
import com.mes.warehouse.entity.StockStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByProductCode(String productCode);

    List<Product> findByWarehouseLocation(String warehouseLocation);

    List<Product> findByStockStatus(StockStatus stockStatus);

    @Query("SELECT p FROM Product p WHERE p.quantityOnHand < p.reorderPoint")
    List<Product> findProductsNeedingReorder();

    @Query("SELECT p FROM Product p WHERE p.warehouseLocation = :location AND p.stockStatus = :status")
    List<Product> findByLocationAndStatus(@Param("location") String location,
            @Param("status") StockStatus status);
}
