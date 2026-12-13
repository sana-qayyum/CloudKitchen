package com.cloudkitchen.strategy;

/**
 * Charges a fixed flat delivery fee regardless of distance.
 */
public class FlatDeliveryFeeStrategy implements DeliveryFeeStrategy {
    private static final double FLAT_FEE = 3.00;

    @Override
    public double calculateFee(double subtotal, double distanceKm) {
        return FLAT_FEE;
    }

    @Override
    public String getStrategyName() {
        return "Flat Delivery Fee ($3.00)";
    }
}
