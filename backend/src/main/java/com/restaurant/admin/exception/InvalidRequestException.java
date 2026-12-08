package com.restaurant.admin.exception;

/**
 * Thrown when a client supplies semantically invalid query parameters or request payloads.
 */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
