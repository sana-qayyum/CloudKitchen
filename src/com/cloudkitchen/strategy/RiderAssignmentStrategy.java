package com.cloudkitchen.strategy;

import com.cloudkitchen.model.DeliveryPartner;
import java.util.List;

/**
 * Strategy interface for selecting an available delivery rider for an order.
 */
public interface RiderAssignmentStrategy {
    DeliveryPartner selectRider(List<DeliveryPartner> riders);

    String getStrategyName();
}
