package com.restaurant.admin.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standardized JSON error payload returned by the REST API.
 */
public record ApiErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
}
