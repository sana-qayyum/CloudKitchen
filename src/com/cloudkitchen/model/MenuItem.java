package com.cloudkitchen.model;

import com.cloudkitchen.util.InputValidator;
import java.io.Serializable;

/**
 * Abstract parent class for all menu items sold by virtual brands.
 * Demonstrates Encapsulation, Abstraction, and Inheritance.
 */
public abstract class MenuItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String brandId;
    private String name;
    private String description;
    private double price;
    private boolean available;

    protected MenuItem(String id, String brandId, String name, String description, double price) {
        this.id = InputValidator.requireNonBlank(id, "Menu item ID");
        this.brandId = InputValidator.requireNonBlank(brandId, "Brand ID");
        setName(name);
        setDescription(description);
        setPrice(price);
        this.available = true;
    }

    public String getId() {
        return id;
    }

    public String getBrandId() {
        return brandId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = InputValidator.requireNonBlank(name, "Item name");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = InputValidator.requireNonBlank(description, "Item description");
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = InputValidator.requirePositive(price, "Item price");
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * Polymorphic category name implemented by subclasses.
     */
    public abstract String getCategory();

    /**
     * Polymorphic preparation time in minutes.
     */
    public abstract int getPreparationMinutes();

    /**
     * Polymorphic details string tailored to each item subtype.
     */
    public abstract String getDisplayDetails();

    @Override
    public String toString() {
        return name + " [" + getCategory() + "] - $" + String.format("%.2f", price);
    }
}
