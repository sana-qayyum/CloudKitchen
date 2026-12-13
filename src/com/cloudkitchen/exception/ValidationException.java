package com.cloudkitchen.exception;

/**
 * Thrown when input or entity validation fails.
 */
public class ValidationException extends CloudKitchenException {
    public ValidationException(String message) {
        super(message);
    }
}
