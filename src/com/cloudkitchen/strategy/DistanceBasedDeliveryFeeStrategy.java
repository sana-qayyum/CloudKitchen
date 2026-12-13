package com.cloudkitchen.strategy;

/**
 * Calculates delivery fee based on simulated distance from the cloud kitchen.
 */
public class DistanceBasedDeliveryFeeStrategy implements DeliveryFeeStrategy {
    private static final double BASE_FEE = 1.50;
    private static final double PER_KM_RATE = 0.80;

    @Override
    public double calculateFee(double subtotal, double distanceKm) {
        double fee = BASE_FEE + (Math.max(0.0, distanceKm) * PER_KM_RATE);
        return Math.round(fee * 100.0) / 100.0;
    }

    @Override
    public String getStrategyName() {
        return "Distance-Based ($1.50 + $0.80/km)";
    }
}
