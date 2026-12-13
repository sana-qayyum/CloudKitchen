package com.cloudkitchen.adapter;

/**
 * Simulated external digital wallet gateway with its own incompatible API.
 * Never performs real financial transactions.
 */
public class MockDigitalWalletGateway {
    public String executeWalletTransfer(String walletId, double value) {
        if (walletId == null || walletId.trim().isEmpty() || value <= 0) {
            return "FAILED:INVALID_WALLET";
        }
        if (walletId.trim().toUpperCase().contains("FAIL")) {
            return "FAILED:INSUFFICIENT_BALANCE";
        }
        return "WALLET_OK_" + System.currentTimeMillis() % 100000;
    }
}
