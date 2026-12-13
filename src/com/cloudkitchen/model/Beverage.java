package com.cloudkitchen.model;

import com.cloudkitchen.util.InputValidator;

/**
 * Represents a drink or beverage item in a brand's menu.
 */
public class Beverage extends MenuItem {
    private static final long serialVersionUID = 1L;

    private String size;
    private boolean chilled;

    public Beverage(String id, String brandId, String name, String description, double price,
                    String size, boolean chilled) {
        super(id, brandId, name, description, price);
        setSize(size);
        this.chilled = chilled;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = InputValidator.requireNonBlank(size, "Beverage size");
    }

    public boolean isChilled() {
        return chilled;
    }

    public void setChilled(boolean chilled) {
        this.chilled = chilled;
    }

    @Override
    public String getCategory() {
        return "Beverage";
    }

    @Override
    public int getPreparationMinutes() {
        return 5;
    }

    @Override
    public String getDisplayDetails() {
        return "Size: " + size + " | " + (chilled ? "Chilled" : "Hot/Room Temp") + " | Prep: " + getPreparationMinutes() + " min";
    }
}
