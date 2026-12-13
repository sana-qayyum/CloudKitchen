package com.cloudkitchen.model;

import com.cloudkitchen.util.InputValidator;

/**
 * Represents a cooked food item in a brand's menu.
 */
public class FoodItem extends MenuItem {
    private static final long serialVersionUID = 1L;

    private boolean vegetarian;
    private String spiceLevel;

    public FoodItem(String id, String brandId, String name, String description, double price,
                    boolean vegetarian, String spiceLevel) {
        super(id, brandId, name, description, price);
        this.vegetarian = vegetarian;
        setSpiceLevel(spiceLevel);
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    public void setVegetarian(boolean vegetarian) {
        this.vegetarian = vegetarian;
    }

    public String getSpiceLevel() {
        return spiceLevel;
    }

    public void setSpiceLevel(String spiceLevel) {
        this.spiceLevel = InputValidator.requireNonBlank(spiceLevel, "Spice level");
    }

    @Override
    public String getCategory() {
        return "Food";
    }

    @Override
    public int getPreparationMinutes() {
        return 15;
    }

    @Override
    public String getDisplayDetails() {
        return (vegetarian ? "Veg" : "Non-Veg") + " | Spice: " + spiceLevel + " | Prep: " + getPreparationMinutes() + " min";
    }
}
