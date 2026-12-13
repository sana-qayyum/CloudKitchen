package com.cloudkitchen.service;

import com.cloudkitchen.exception.InvalidOrderException;
import com.cloudkitchen.model.Cart;
import com.cloudkitchen.model.MenuItem;

/**
 * Manages the active customer shopping cart.
 */
public class CartService {
    private final Cart cart = new Cart();

    public Cart getCart() {
        return cart;
    }

    public void addItem(MenuItem item, int quantity) {
        cart.addItem(item, quantity);
    }

    public void updateQuantity(String menuItemId, int newQuantity) {
        cart.updateQuantity(menuItemId, newQuantity);
    }

    public void removeItem(String menuItemId) {
        cart.removeItem(menuItemId);
    }

    public void clearCart() {
        cart.clear();
    }

    public void validateForCheckout() {
        if (cart.isEmpty()) {
            throw new InvalidOrderException("Shopping cart is empty. Add items before placing an order.");
        }
    }
}
