package com.cloudkitchen.model;

import com.cloudkitchen.util.InputValidator;
import java.io.Serializable;

/**
 * Represents a single item and quantity inside a customer's shopping cart.
 */
public class CartItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final MenuItem menuItem;
    private int quantity;

    public CartItem(MenuItem menuItem, int quantity) {
        if (menuItem == null) {
            throw new IllegalArgumentException("Menu item cannot be null.");
        }
        this.menuItem = menuItem;
        setQuantity(quantity);
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = InputValidator.requirePositiveInt(quantity, "Quantity");
    }

    public double getLineTotal() {
        return menuItem.getPrice() * quantity;
    }
}
