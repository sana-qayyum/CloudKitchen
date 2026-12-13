package com.cloudkitchen.service;

import com.cloudkitchen.exception.InvalidOrderException;
import com.cloudkitchen.exception.ResourceNotFoundException;
import com.cloudkitchen.model.DeliveryPartner;
import com.cloudkitchen.model.Order;
import com.cloudkitchen.model.OrderStatus;
import com.cloudkitchen.repository.OrderRepository;
import com.cloudkitchen.repository.RiderRepository;
import com.cloudkitchen.strategy.NearestRiderStrategy;
import com.cloudkitchen.strategy.RiderAssignmentStrategy;
import com.cloudkitchen.util.IdGenerator;
import java.util.List;

/**
 * Manages delivery partners, rider assignment strategies, and pickup/delivery updates.
 */
public class RiderService {
    private final RiderRepository riderRepository;
    private final OrderRepository orderRepository;
    private RiderAssignmentStrategy assignmentStrategy = new NearestRiderStrategy();

    public RiderService(RiderRepository riderRepository, OrderRepository orderRepository) {
        this.riderRepository = riderRepository;
        this.orderRepository = orderRepository;
    }

    public void setAssignmentStrategy(RiderAssignmentStrategy assignmentStrategy) {
        if (assignmentStrategy != null) {
            this.assignmentStrategy = assignmentStrategy;
        }
    }

    public RiderAssignmentStrategy getAssignmentStrategy() {
        return assignmentStrategy;
    }

    public List<DeliveryPartner> getAllRiders() {
        return riderRepository.findAll();
    }

    public DeliveryPartner addRider(String name, String phone, String vehicleType, double distanceKm) {
        DeliveryPartner rider = new DeliveryPartner(IdGenerator.nextRiderId(), name, phone, vehicleType, distanceKm);
        riderRepository.save(rider);
        return rider;
    }

    public DeliveryPartner assignRiderToOrder(Order order) {
        List<DeliveryPartner> riders = riderRepository.findAll();
        DeliveryPartner selected = assignmentStrategy.selectRider(riders);
        selected.incrementActiveOrders();
        riderRepository.save(selected);
        order.assignRider(selected);
        return selected;
    }

    public void markPickedUp(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        if (order.getAssignedRiderId() == null) {
            throw new InvalidOrderException("No rider is assigned to order " + orderId);
        }
        order.transitionStatus(OrderStatus.PICKED_UP, "Picked up by " + order.getAssignedRiderName());
        orderRepository.save(order);
    }

    public void markDelivered(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        order.transitionStatus(OrderStatus.DELIVERED, "Delivered by " + order.getAssignedRiderName());
        orderRepository.save(order);

        if (order.getAssignedRiderId() != null) {
            riderRepository.findById(order.getAssignedRiderId()).ifPresent(rider -> {
                rider.decrementActiveOrders();
                riderRepository.save(rider);
            });
        }
    }
}
