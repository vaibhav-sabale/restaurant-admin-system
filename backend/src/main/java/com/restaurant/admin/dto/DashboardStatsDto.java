package com.restaurant.admin.dto;

import com.restaurant.admin.entity.OrderStatus;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Aggregated order counts and revenue metrics for the admin dashboard.
 */
public record DashboardStatsDto(
        long totalOrders,
        long activeOrders,
        BigDecimal totalRevenue,
        BigDecimal deliveredRevenue,
        Map<OrderStatus, Long> statusCounts
) {
}
