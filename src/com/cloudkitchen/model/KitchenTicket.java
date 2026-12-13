package com.cloudkitchen.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a kitchen preparation ticket generated when an order is placed.
 */
public class KitchenTicket implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String ticketId;
    private final String orderId;
    private final String brandName;
    private final String itemsSummary;
    private final int estimatedPrepMinutes;
    private final String createdAt;
    private boolean accepted;
    private boolean ready;

    public KitchenTicket(String ticketId, String orderId, String brandName, String itemsSummary, int estimatedPrepMinutes) {
        this.ticketId = ticketId;
        this.orderId = orderId;
        this.brandName = brandName;
        this.itemsSummary = itemsSummary;
        this.estimatedPrepMinutes = estimatedPrepMinutes;
        this.createdAt = LocalDateTime.now().format(FMT);
    }

    public String getTicketId() {
        return ticketId;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getBrandName() {
        return brandName;
    }

    public String getItemsSummary() {
        return itemsSummary;
    }

    public int getEstimatedPrepMinutes() {
        return estimatedPrepMinutes;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public boolean isAccepted() {
        return accepted;
    }

    public void markAccepted() {
        this.accepted = true;
    }

    public boolean isReady() {
        return ready;
    }

    public void markReady() {
        this.accepted = true;
        this.ready = true;
    }
}
