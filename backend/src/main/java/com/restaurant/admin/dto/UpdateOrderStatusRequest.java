package com.restaurant.admin.dto;

import com.restaurant.admin.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for updating an order's lifecycle status.
 */
public record UpdateOrderStatusRequest(
        @NotNull(message = "Order status is required")
        OrderStatus status
) {
}
