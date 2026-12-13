package com.cloudkitchen.exception;

/**
 * Thrown when simulated payment processing fails.
 */
public class PaymentFailedException extends CloudKitchenException {
    public PaymentFailedException(String message) {
        super(message);
    }
}
