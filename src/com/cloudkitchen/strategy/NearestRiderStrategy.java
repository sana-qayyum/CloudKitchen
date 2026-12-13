package com.cloudkitchen.strategy;

import com.cloudkitchen.exception.ResourceNotFoundException;
import com.cloudkitchen.model.DeliveryPartner;
import java.util.Comparator;
import java.util.List;

/**
 * Assigns the closest available rider to the cloud kitchen.
 */
public class NearestRiderStrategy implements RiderAssignmentStrategy {
    @Override
    public DeliveryPartner selectRider(List<DeliveryPartner> riders) {
        return riders.stream()
                .filter(DeliveryPartner::isAvailable)
                .min(Comparator.comparingDouble(DeliveryPartner::getDistanceFromKitchenKm)
                        .thenComparingInt(DeliveryPartner::getActiveOrdersCount))
                .orElseThrow(() -> new ResourceNotFoundException("No available riders found."));
    }

    @Override
    public String getStrategyName() {
        return "Nearest Rider";
    }
}
