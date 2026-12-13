package com.cloudkitchen.adapter;

import com.cloudkitchen.model.PaymentResult;

/**
 * Common target interface used by the Cloud Kitchen checkout system.
 */
public interface PaymentProcessor {
    PaymentResult processPayment(double amount, String accountReference);

    String getMethodName();
}
