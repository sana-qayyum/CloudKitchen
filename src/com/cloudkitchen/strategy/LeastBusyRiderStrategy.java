package com.cloudkitchen.strategy;

import com.cloudkitchen.exception.ResourceNotFoundException;
import com.cloudkitchen.model.DeliveryPartner;
import java.util.Comparator;
import java.util.List;

/**
 * Assigns the available rider with the fewest active orders.
 */
public class LeastBusyRiderStrategy implements RiderAssignmentStrategy {
    @Override
    public DeliveryPartner selectRider(List<DeliveryPartner> riders) {
        return riders.stream()
                .filter(DeliveryPartner::isAvailable)
                .min(Comparator.comparingInt(DeliveryPartner::getActiveOrdersCount)
                        .thenComparingDouble(DeliveryPartner::getDistanceFromKitchenKm))
                .orElseThrow(() -> new ResourceNotFoundException("No available riders found."));
    }

    @Override
    public String getStrategyName() {
        return "Least Busy Rider";
    }
}
