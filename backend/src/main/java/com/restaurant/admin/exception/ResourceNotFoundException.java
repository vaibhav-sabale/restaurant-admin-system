package com.restaurant.admin.exception;

/**
 * Thrown when a requested domain entity (such as an order or menu item) cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
