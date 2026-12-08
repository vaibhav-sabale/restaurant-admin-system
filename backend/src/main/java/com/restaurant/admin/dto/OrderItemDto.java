package com.restaurant.admin.dto;

import java.math.BigDecimal;

/**
 * Response representation of an ordered food line item.
 */
public record OrderItemDto(
        Long id,
        Long foodItemId,
        String itemName,
        String category,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {
}
