package com.cloudkitchen.model;

import java.io.Serializable;

/**
 * Represents the outcome of a simulated payment transaction.
 */
public class PaymentResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean success;
    private final String transactionId;
    private final String paymentMethod;
    private final double amount;
    private final String message;

    public PaymentResult(boolean success, String transactionId, String paymentMethod, double amount, String message) {
        this.success = success;
        this.transactionId = transactionId;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public double getAmount() {
        return amount;
    }

    public String getMessage() {
        return message;
    }
}
