package com.cloudkitchen.adapter;

import com.cloudkitchen.model.PaymentResult;
import com.cloudkitchen.util.IdGenerator;

/**
 * Adapts MockCardGateway's chargeCreditCard API to the PaymentProcessor interface.
 */
public class CardPaymentAdapter implements PaymentProcessor {
    private final MockCardGateway gateway = new MockCardGateway();

    @Override
    public PaymentResult processPayment(double amount, String accountReference) {
        boolean approved = gateway.chargeCreditCard(accountReference, amount);
        String txId = IdGenerator.nextPaymentId();
        if (approved) {
            return new PaymentResult(true, txId, getMethodName(), amount,
                    "Card payment approved (Ref: " + maskCard(accountReference) + ")");
        }
        return new PaymentResult(false, txId, getMethodName(), amount,
                "Card payment declined. Use >= 8 digits and do not start with 0000.");
    }

    @Override
    public String getMethodName() {
        return "Card Payment";
    }

    private String maskCard(String card) {
        String clean = card.trim();
        if (clean.length() <= 4) {
            return "****";
        }
        return "****" + clean.substring(clean.length() - 4);
    }
}
