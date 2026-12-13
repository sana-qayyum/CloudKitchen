package com.cloudkitchen.exception;

/**
 * Thrown when an invalid order operation or status transition is attempted.
 */
public class InvalidOrderException extends CloudKitchenException {
    public InvalidOrderException(String message) {
        super(message);
    }
}
