package com.mes.digitalfactory.entity;

import com.mes.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "shop_order", indexes = {
        @Index(name = "idx_shop_order_number_tenant", columnList = "order_number, tenant_id"),
        @Index(name = "idx_shop_order_tenant_id", columnList = "tenant_id")
})
@Getter
@Setter
public class ShopOrder extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", nullable = false)
    private String orderNumber;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "status")
    private String status;

    @Column(name = "priority")
    private Integer priority;

    @Column(name = "scheduled_start_date")
    private LocalDateTime scheduledStartDate;

    @Column(name = "scheduled_end_date")
    private LocalDateTime scheduledEndDate;

    @Column(name = "actual_start_date")
    private LocalDateTime actualStartDate;

    @Column(name = "actual_end_date")
    private LocalDateTime actualEndDate;
}
