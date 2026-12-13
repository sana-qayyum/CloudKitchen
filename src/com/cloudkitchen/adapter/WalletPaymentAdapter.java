package com.cloudkitchen.adapter;

import com.cloudkitchen.model.PaymentResult;
import com.cloudkitchen.util.IdGenerator;

/**
 * Adapts MockDigitalWalletGateway's executeWalletTransfer API to PaymentProcessor.
 */
public class WalletPaymentAdapter implements PaymentProcessor {
    private final MockDigitalWalletGateway gateway = new MockDigitalWalletGateway();

    @Override
    public PaymentResult processPayment(double amount, String accountReference) {
        String response = gateway.executeWalletTransfer(accountReference, amount);
        String txId = IdGenerator.nextPaymentId();
        if (response != null && response.startsWith("WALLET_OK_")) {
            return new PaymentResult(true, txId, getMethodName(), amount,
                    "Digital wallet transfer succeeded (" + response + ")");
        }
        return new PaymentResult(false, txId, getMethodName(), amount,
                "Digital wallet transfer failed (" + response + ")");
    }

    @Override
    public String getMethodName() {
        return "Digital Wallet";
    }
}
