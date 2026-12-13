package com.cloudkitchen.strategy;

/**
 * Strategy interface for calculating delivery fees dynamically at runtime.
 */
public interface DeliveryFeeStrategy {
    double calculateFee(double subtotal, double distanceKm);

    String getStrategyName();
}
