package com.cloudkitchen.service;

import com.cloudkitchen.exception.InvalidOrderException;
import com.cloudkitchen.exception.ResourceNotFoundException;
import com.cloudkitchen.model.Order;
import com.cloudkitchen.model.OrderStatus;
import com.cloudkitchen.repository.OrderRepository;
import java.util.List;

/**
 * Manages orders, order history, and validated status transitions.
 */
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }

    public List<Order> getPendingOrders() {
        return orderRepository.findAll().stream()
                .filter(o -> o.getStatus() != OrderStatus.DELIVERED && o.getStatus() != OrderStatus.CANCELLED)
                .toList();
    }

    public void saveOrder(Order order) {
        orderRepository.save(order);
    }

    public void cancelOrder(String orderId, String reason) {
        Order order = getOrderById(orderId);
        if (order.getStatus() != OrderStatus.PLACED && order.getStatus() != OrderStatus.PREPARING) {
            throw new InvalidOrderException("Order " + orderId + " cannot be cancelled in status " + order.getStatus());
        }
        order.transitionStatus(OrderStatus.CANCELLED, reason == null ? "Cancelled by user" : reason);
        orderRepository.save(order);
    }
}
