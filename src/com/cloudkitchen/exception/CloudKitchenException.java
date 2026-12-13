package com.cloudkitchen.exception;

/**
 * Base custom exception for all Cloud Kitchen domain errors.
 */
public class CloudKitchenException extends RuntimeException {
    public CloudKitchenException(String message) {
        super(message);
    }

    public CloudKitchenException(String message, Throwable cause) {
        super(message, cause);
    }
}
