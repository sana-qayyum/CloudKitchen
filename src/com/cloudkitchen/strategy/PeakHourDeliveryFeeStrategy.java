package com.cloudkitchen.strategy;

/**
 * Applies a peak-hour surge multiplier on top of distance-based delivery pricing.
 */
public class PeakHourDeliveryFeeStrategy implements DeliveryFeeStrategy {
    private static final double BASE_FEE = 2.50;
    private static final double PER_KM_RATE = 1.00;
    private static final double SURGE_MULTIPLIER = 1.5;

    @Override
    public double calculateFee(double subtotal, double distanceKm) {
        double fee = (BASE_FEE + Math.max(0.0, distanceKm) * PER_KM_RATE) * SURGE_MULTIPLIER;
        return Math.round(fee * 100.0) / 100.0;
    }

    @Override
    public String getStrategyName() {
        return "Peak-Hour Surge (1.5x)";
    }
}
