package com.restaurant.admin.dto;

import com.restaurant.admin.entity.OrderStatus;
import com.restaurant.admin.entity.OrderType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Summary projection displayed in the admin dashboard orders table.
 */
public record OrderSummaryDto(
        Long id,
        String orderCode,
        String customerName,
        String mobileNumber,
        OrderType orderType,
        BigDecimal totalAmount,
        OrderStatus status,
        int itemCount,
        LocalDateTime orderDate,
        LocalDateTime updatedAt
) {
}
