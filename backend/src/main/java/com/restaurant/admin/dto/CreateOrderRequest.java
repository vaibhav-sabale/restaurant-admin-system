package com.restaurant.admin.dto;

import com.restaurant.admin.entity.OrderType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Validated request payload for creating a new restaurant order.
 */
public record CreateOrderRequest(
        @NotBlank(message = "Customer name is required")
        @Size(max = 120, message = "Customer name must not exceed 120 characters")
        String customerName,

        @NotBlank(message = "Mobile number is required")
        @Pattern(regexp = "^[+0-9\\-()\\s]{7,20}$", message = "Mobile number must be 7-20 valid phone characters")
        String mobileNumber,

        @Email(message = "Customer email must be valid")
        @Size(max = 150, message = "Email must not exceed 150 characters")
        String customerEmail,

        OrderType orderType,

        @Size(max = 255, message = "Delivery address must not exceed 255 characters")
        String deliveryAddress,

        @Size(max = 500, message = "Notes must not exceed 500 characters")
        String notes,

        @NotEmpty(message = "Order must contain at least one item")
        @Valid
        List<CreateOrderItemRequest> items
) {
}
