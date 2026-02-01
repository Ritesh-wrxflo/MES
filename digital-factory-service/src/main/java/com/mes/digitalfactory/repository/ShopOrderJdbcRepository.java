package com.mes.digitalfactory.repository;

import com.mes.common.context.TenantContext;
import com.mes.digitalfactory.entity.ShopOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

/**
 * Custom JDBC repository for high-performance operations.
 * Used ONLY for bulk inserts, complex reporting, and performance-critical
 * queries.
 */
@Repository
@RequiredArgsConstructor
public class ShopOrderJdbcRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    /**
     * Batch insert for importing large number of shop orders.
     * CRITICAL: Safely injects tenant_id from TenantContext to prevent data leaks.
     */
    public int[] batchInsert(List<ShopOrder> shopOrders) {
        String tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new SecurityException("Tenant context not available");
        }

        String sql = """
                INSERT INTO shop_order (tenant_id, order_number, product_name,
                                         quantity, status, priority, scheduled_start_date,
                                         scheduled_end_date, actual_start_date, actual_end_date,
                                         created_at, updated_at, created_by)
                VALUES (:tenantId, :orderNumber, :productName,
                        :quantity, :status, :priority, :scheduledStartDate,
                        :scheduledEndDate, :actualStartDate, :actualEndDate,
                        GETDATE(), GETDATE(), :createdBy)
                """;

        SqlParameterSource[] batchParams = shopOrders.stream()
                .map(order -> new MapSqlParameterSource()
                        .addValue("tenantId", tenantId) // Injected from context
                        .addValue("orderNumber", order.getOrderNumber())
                        .addValue("productName", order.getProductName())
                        .addValue("quantity", order.getQuantity())
                        .addValue("status", order.getStatus())
                        .addValue("priority", order.getPriority())
                        .addValue("scheduledStartDate", order.getScheduledStartDate())
                        .addValue("scheduledEndDate", order.getScheduledEndDate())
                        .addValue("actualStartDate", order.getActualStartDate())
                        .addValue("actualEndDate", order.getActualEndDate())
                        .addValue("createdBy", order.getCreatedBy()))
                .toArray(SqlParameterSource[]::new);

        return jdbcTemplate.batchUpdate(sql, batchParams);
    }

    /**
     * Paged select using SQL Server OFFSET/FETCH with tenant isolation.
     */
    public List<ShopOrder> findPagedOrders(int page, int pageSize) {
        String tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new SecurityException("Tenant context not available");
        }

        String sql = """
                SELECT id, tenant_id, order_number, product_name,
                       quantity, status, priority, scheduled_start_date,
                       scheduled_end_date, actual_start_date, actual_end_date,
                       created_at, updated_at, created_by
                FROM shop_order
                WHERE tenant_id = :tenantId
                ORDER BY priority DESC, scheduled_start_date ASC
                OFFSET :offset ROWS
                FETCH NEXT :pageSize ROWS ONLY
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("tenantId", tenantId) // WHERE clause enforces isolation
                .addValue("offset", page * pageSize)
                .addValue("pageSize", pageSize);

        return jdbcTemplate.query(sql, params, (rs, rowNum) -> {
            ShopOrder order = new ShopOrder();
            order.setId(rs.getLong("id"));
            order.setTenantId(rs.getString("tenant_id"));
            order.setOrderNumber(rs.getString("order_number"));
            order.setProductName(rs.getString("product_name"));
            order.setQuantity(rs.getInt("quantity"));
            order.setStatus(rs.getString("status"));
            order.setPriority(rs.getInt("priority"));

            Timestamp schedStart = rs.getTimestamp("scheduled_start_date");
            if (schedStart != null)
                order.setScheduledStartDate(schedStart.toLocalDateTime());

            Timestamp schedEnd = rs.getTimestamp("scheduled_end_date");
            if (schedEnd != null)
                order.setScheduledEndDate(schedEnd.toLocalDateTime());

            Timestamp actualStart = rs.getTimestamp("actual_start_date");
            if (actualStart != null)
                order.setActualStartDate(actualStart.toLocalDateTime());

            Timestamp actualEnd = rs.getTimestamp("actual_end_date");
            if (actualEnd != null)
                order.setActualEndDate(actualEnd.toLocalDateTime());

            order.setCreatedBy(rs.getString("created_by"));
            order.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            order.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
            return order;
        });
    }
}
