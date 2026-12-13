package com.cloudkitchen.service;

import com.cloudkitchen.exception.ResourceNotFoundException;
import com.cloudkitchen.model.KitchenTicket;
import com.cloudkitchen.model.Order;
import com.cloudkitchen.model.OrderItem;
import com.cloudkitchen.model.OrderStatus;
import com.cloudkitchen.repository.KitchenTicketRepository;
import com.cloudkitchen.repository.OrderRepository;
import com.cloudkitchen.util.IdGenerator;
import java.util.List;

/**
 * Manages kitchen tickets and kitchen preparation workflow.
 */
public class KitchenService {
    private final KitchenTicketRepository ticketRepository;
    private final OrderRepository orderRepository;

    public KitchenService(KitchenTicketRepository ticketRepository, OrderRepository orderRepository) {
        this.ticketRepository = ticketRepository;
        this.orderRepository = orderRepository;
    }

    public KitchenTicket createTicket(Order order, int estimatedMinutes) {
        StringBuilder summary = new StringBuilder();
        for (OrderItem item : order.getItems()) {
            if (!summary.isEmpty()) {
                summary.append(", ");
            }
            summary.append(item.getQuantity()).append("x ").append(item.getItemName());
        }
        KitchenTicket ticket = new KitchenTicket(
                IdGenerator.nextTicketId(),
                order.getOrderId(),
                order.getBrandName(),
                summary.toString(),
                estimatedMinutes
        );
        ticketRepository.save(ticket);
        order.setKitchenTicketId(ticket.getTicketId());
        return ticket;
    }

    public List<KitchenTicket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public KitchenTicket getTicketByOrderId(String orderId) {
        return ticketRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Kitchen ticket not found for order: " + orderId));
    }

    public void acceptOrder(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        order.transitionStatus(OrderStatus.PREPARING, "Accepted by kitchen staff");
        ticketRepository.findByOrderId(orderId).ifPresent(ticket -> {
            ticket.markAccepted();
            ticketRepository.save(ticket);
        });
        orderRepository.save(order);
    }

    public void markOrderReady(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        order.transitionStatus(OrderStatus.READY, "Food packed and ready for pickup");
        ticketRepository.findByOrderId(orderId).ifPresent(ticket -> {
            ticket.markReady();
            ticketRepository.save(ticket);
        });
        orderRepository.save(order);
    }
}
