package com.cloudkitchen.exception;

/**
 * Thrown when a requested brand, menu item, order, or rider cannot be found.
 */
public class ResourceNotFoundException extends CloudKitchenException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
