package com.restaurant.admin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Line item input when creating a new customer order.
 */
public record CreateOrderItemRequest(
        @NotNull(message = "Food item ID is required")
        Long foodItemId,

        @Min(value = 1, message = "Quantity must be at least 1")
        int quantity
) {
}
