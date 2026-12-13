package com.cloudkitchen.model;

import com.cloudkitchen.util.InputValidator;

/**
 * Represents a combo deal or bundle offered by a virtual brand.
 */
public class Deal extends MenuItem {
    private static final long serialVersionUID = 1L;

    private String includedItems;
    private double discountPercentage;

    public Deal(String id, String brandId, String name, String description, double price,
                String includedItems, double discountPercentage) {
        super(id, brandId, name, description, price);
        setIncludedItems(includedItems);
        setDiscountPercentage(discountPercentage);
    }

    public String getIncludedItems() {
        return includedItems;
    }

    public void setIncludedItems(String includedItems) {
        this.includedItems = InputValidator.requireNonBlank(includedItems, "Included items");
    }

    public double getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(double discountPercentage) {
        if (discountPercentage < 0 || discountPercentage > 90) {
            throw new com.cloudkitchen.exception.ValidationException("Discount percentage must be between 0 and 90.");
        }
        this.discountPercentage = discountPercentage;
    }

    @Override
    public String getCategory() {
        return "Deal";
    }

    @Override
    public int getPreparationMinutes() {
        return 20;
    }

    @Override
    public String getDisplayDetails() {
        return "Includes: " + includedItems + " | Save " + String.format("%.0f%%", discountPercentage)
                + " | Prep: " + getPreparationMinutes() + " min";
    }
}
