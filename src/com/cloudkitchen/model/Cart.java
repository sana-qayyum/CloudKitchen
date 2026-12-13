package com.cloudkitchen.model;

import com.cloudkitchen.exception.ValidationException;
import com.cloudkitchen.util.InputValidator;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Shopping cart holding selected menu items for an order.
 */
public class Cart implements Serializable {
    private static final long serialVersionUID = 1L;

    private String brandId;
    private final List<CartItem> items = new ArrayList<>();

    public String getBrandId() {
        return brandId;
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void addItem(MenuItem item, int quantity) {
        if (item == null) {
            throw new ValidationException("Menu item cannot be null.");
        }
        if (!item.isAvailable()) {
            throw new ValidationException(item.getName() + " is currently unavailable.");
        }
        InputValidator.requirePositiveInt(quantity, "Quantity");

        if (brandId != null && !brandId.equals(item.getBrandId())) {
            throw new ValidationException("Cart already contains items from another brand. Clear cart first to switch brands.");
        }
        if (brandId == null) {
            brandId = item.getBrandId();
        }

        for (CartItem existing : items) {
            if (existing.getMenuItem().getId().equals(item.getId())) {
                existing.setQuantity(existing.getQuantity() + quantity);
                return;
            }
        }
        items.add(new CartItem(item, quantity));
    }

    public void updateQuantity(String menuItemId, int newQuantity) {
        InputValidator.requirePositiveInt(newQuantity, "Quantity");
        for (CartItem item : items) {
            if (item.getMenuItem().getId().equals(menuItemId)) {
                item.setQuantity(newQuantity);
                return;
            }
        }
        throw new ValidationException("Item not found in cart: " + menuItemId);
    }

    public void removeItem(String menuItemId) {
        items.removeIf(item -> item.getMenuItem().getId().equals(menuItemId));
        if (items.isEmpty()) {
            brandId = null;
        }
    }

    public void clear() {
        items.clear();
        brandId = null;
    }

    public double getSubtotal() {
        double sum = 0.0;
        for (CartItem item : items) {
            sum += item.getLineTotal();
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    public int getTotalItemCount() {
        int count = 0;
        for (CartItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }
}
