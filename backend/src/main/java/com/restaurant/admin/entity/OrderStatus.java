package com.restaurant.admin.entity;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Represents the lifecycle status of a customer restaurant order.
 */
public enum OrderStatus {
    PENDING,
    CONFIRMED,
    PREPARING,
    READY,
    DELIVERED,
    CANCELLED;

    public static OrderStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toUpperCase();
        for (OrderStatus status : values()) {
            if (status.name().equals(normalized)) {
                return status;
            }
        }
        String allowed = Arrays.stream(values())
                .map(Enum::name)
                .collect(Collectors.joining(", "));
        throw new IllegalArgumentException(
                "Invalid order status '" + value + "'. Allowed values: " + allowed
        );
    }
}
