package com.restaurant.admin.dto;

import com.restaurant.admin.entity.OrderStatus;
import com.restaurant.admin.entity.OrderType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Complete order details including customer metadata and food items.
 */
public record OrderDetailDto(
        Long id,
        String orderCode,
        String customerName,
        String mobileNumber,
        String customerEmail,
        OrderType orderType,
        String deliveryAddress,
        BigDecimal totalAmount,
        OrderStatus status,
        String notes,
        LocalDateTime orderDate,
        LocalDateTime updatedAt,
        List<OrderItemDto> items
) {
}
