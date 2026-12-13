package com.cloudkitchen.model;

import com.cloudkitchen.exception.InvalidOrderException;
import com.cloudkitchen.util.InputValidator;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a customer order with protected totals and validated lifecycle transitions.
 */
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String orderId;
    private final String brandId;
    private final String brandName;
    private final String customerName;
    private final String deliveryAddress;
    private final double distanceKm;
    private final List<OrderItem> items;
    private final double subtotal;
    private final double deliveryFee;
    private final double totalAmount;
    private final String deliveryStrategyName;
    private final String paymentMethod;
    private final String paymentTransactionId;
    private final String createdAt;

    private OrderStatus status;
    private String kitchenTicketId;
    private String assignedRiderId;
    private String assignedRiderName;
    private final List<String> statusHistory = new ArrayList<>();

    public Order(String orderId, String brandId, String brandName, String customerName,
                 String deliveryAddress, double distanceKm, List<OrderItem> items,
                 double subtotal, double deliveryFee, String deliveryStrategyName,
                 String paymentMethod, String paymentTransactionId) {
        this.orderId = InputValidator.requireNonBlank(orderId, "Order ID");
        this.brandId = InputValidator.requireNonBlank(brandId, "Brand ID");
        this.brandName = InputValidator.requireNonBlank(brandName, "Brand name");
        this.customerName = InputValidator.requireNonBlank(customerName, "Customer name");
        this.deliveryAddress = InputValidator.requireNonBlank(deliveryAddress, "Delivery address");
        this.distanceKm = InputValidator.requireNonNegative(distanceKm, "Distance");
        if (items == null || items.isEmpty()) {
            throw new InvalidOrderException("Order must contain at least one item.");
        }
        this.items = new ArrayList<>(items);
        this.subtotal = Math.round(InputValidator.requirePositive(subtotal, "Subtotal") * 100.0) / 100.0;
        this.deliveryFee = Math.round(InputValidator.requireNonNegative(deliveryFee, "Delivery fee") * 100.0) / 100.0;
        this.totalAmount = Math.round((this.subtotal + this.deliveryFee) * 100.0) / 100.0;
        this.deliveryStrategyName = InputValidator.requireNonBlank(deliveryStrategyName, "Delivery strategy");
        this.paymentMethod = InputValidator.requireNonBlank(paymentMethod, "Payment method");
        this.paymentTransactionId = InputValidator.requireNonBlank(paymentTransactionId, "Transaction ID");
        this.createdAt = LocalDateTime.now().format(FMT);
        this.status = OrderStatus.PLACED;
        this.statusHistory.add(this.createdAt + " - PLACED (Order confirmed)");
    }

    public String getOrderId() {
        return orderId;
    }

    public String getBrandId() {
        return brandId;
    }

    public String getBrandName() {
        return brandName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getDeliveryStrategyName() {
        return deliveryStrategyName;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentTransactionId() {
        return paymentTransactionId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void transitionStatus(OrderStatus nextStatus, String note) {
        if (!this.status.canTransitionTo(nextStatus)) {
            throw new InvalidOrderException(
                    "Invalid status transition for " + orderId + ": " + this.status + " -> " + nextStatus);
        }
        this.status = nextStatus;
        String timestamp = LocalDateTime.now().format(FMT);
        String detail = (note == null || note.isBlank()) ? "" : " (" + note + ")";
        this.statusHistory.add(timestamp + " - " + nextStatus + detail);
    }

    public String getKitchenTicketId() {
        return kitchenTicketId;
    }

    public void setKitchenTicketId(String kitchenTicketId) {
        this.kitchenTicketId = InputValidator.requireNonBlank(kitchenTicketId, "Kitchen ticket ID");
    }

    public String getAssignedRiderId() {
        return assignedRiderId;
    }

    public String getAssignedRiderName() {
        return assignedRiderName;
    }

    public void assignRider(DeliveryPartner rider) {
        if (rider == null) {
            throw new InvalidOrderException("Assigned rider cannot be null.");
        }
        this.assignedRiderId = rider.getId();
        this.assignedRiderName = rider.getName();
    }

    public List<String> getStatusHistory() {
        return Collections.unmodifiableList(statusHistory);
    }
}
