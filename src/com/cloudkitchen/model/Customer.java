package com.cloudkitchen.model;

import com.cloudkitchen.util.InputValidator;

/**
 * Represents a customer placing food orders.
 */
public class Customer extends User {
    private static final long serialVersionUID = 1L;

    private String deliveryAddress;

    public Customer(String id, String name, String phone, String deliveryAddress) {
        super(id, name, phone);
        setDeliveryAddress(deliveryAddress);
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = InputValidator.requireNonBlank(deliveryAddress, "Delivery address");
    }

    @Override
    public String getRole() {
        return "Customer";
    }
}
