package com.cloudkitchen.adapter;

/**
 * Simulated external card gateway with its own incompatible API.
 * Never performs real financial transactions.
 */
public class MockCardGateway {
    public boolean chargeCreditCard(String cardNumber, double totalDollars) {
        if (cardNumber == null || cardNumber.trim().length() < 8 || totalDollars <= 0) {
            return false;
        }
        String clean = cardNumber.replaceAll("\\s+", "");
        // Simulate card decline when card number starts with "0000"
        return !clean.startsWith("0000");
    }
}
