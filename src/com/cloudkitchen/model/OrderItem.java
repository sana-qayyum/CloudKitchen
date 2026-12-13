package com.cloudkitchen.model;

import java.io.Serializable;

/**
 * Immutable snapshot of a menu item inside a placed order.
 */
public class OrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String itemId;
    private final String itemName;
    private final String category;
    private final double unitPrice;
    private final int quantity;

    public OrderItem(String itemId, String itemName, String category, double unitPrice, int quantity) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.category = category;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public String getCategory() {
        return category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getLineTotal() {
        return Math.round(unitPrice * quantity * 100.0) / 100.0;
    }
}
