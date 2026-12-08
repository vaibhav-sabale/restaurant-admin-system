package com.restaurant.admin.dto;

import java.math.BigDecimal;

/**
 * Menu food item representation exposed for creating/viewing menu options.
 */
public record FoodItemDto(
        Long id,
        String name,
        String category,
        String description,
        BigDecimal price,
        boolean available
) {
}
