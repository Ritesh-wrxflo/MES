package com.mes.digitalfactory.controller;

import com.mes.digitalfactory.entity.ShopOrder;
import com.mes.digitalfactory.repository.ShopOrderJdbcRepository;
import com.mes.digitalfactory.repository.ShopOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/digital-factory/shop-orders")
@RequiredArgsConstructor
public class ShopOrderController {
    private final ShopOrderRepository shopOrderRepository; // Primary - JPA
    private final ShopOrderJdbcRepository shopOrderJdbcRepository; // Secondary - Custom queries

    @GetMapping
    public Page<ShopOrder> getAllOrders(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("priority").descending());
        return shopOrderRepository.findAll(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShopOrder> getOrderById(@PathVariable Long id) {
        return shopOrderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/order-number/{orderNumber}")
    public ResponseEntity<ShopOrder> getOrderByNumber(@PathVariable String orderNumber) {
        return shopOrderRepository.findByOrderNumber(orderNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/status/{status}")
    public List<ShopOrder> getOrdersByStatus(@PathVariable String status) {
        return shopOrderRepository.findByStatus(status);
    }

    @GetMapping("/high-priority")
    public List<ShopOrder> getHighPriorityOrders(@RequestParam(defaultValue = "5") Integer minPriority) {
        return shopOrderRepository.findHighPriorityOrders(minPriority);
    }

    @PostMapping
    public ShopOrder createOrder(@RequestBody ShopOrder shopOrder) {
        if (shopOrder.getStatus() == null) {
            shopOrder.setStatus("PLANNED");
        }
        return shopOrderRepository.save(shopOrder);
    }

    @PostMapping("/batch")
    public ResponseEntity<String> batchImport(@RequestBody List<ShopOrder> shopOrders) {
        int[] results = shopOrderJdbcRepository.batchInsert(shopOrders);
        return ResponseEntity.ok("Imported " + results.length + " shop orders");
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ShopOrder> updateOrderStatus(@PathVariable Long id,
            @RequestParam String status) {
        return shopOrderRepository.findById(id)
                .map(order -> {
                    order.setStatus(status);
                    if ("IN_PROGRESS".equals(status) && order.getActualStartDate() == null) {
                        order.setActualStartDate(LocalDateTime.now());
                    } else if ("COMPLETED".equals(status) && order.getActualEndDate() == null) {
                        order.setActualEndDate(LocalDateTime.now());
                    }
                    return ResponseEntity.ok(shopOrderRepository.save(order));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
