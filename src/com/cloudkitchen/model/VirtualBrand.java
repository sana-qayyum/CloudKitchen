package com.cloudkitchen.model;

import com.cloudkitchen.util.InputValidator;
import java.io.Serializable;

/**
 * Represents a virtual food brand operating inside the shared cloud kitchen.
 */
public class VirtualBrand implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private String cuisineType;
    private String description;
    private boolean active;

    public VirtualBrand(String id, String name, String cuisineType, String description) {
        this.id = InputValidator.requireNonBlank(id, "Brand ID");
        setName(name);
        setCuisineType(cuisineType);
        setDescription(description);
        this.active = true;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = InputValidator.requireNonBlank(name, "Brand name");
    }

    public String getCuisineType() {
        return cuisineType;
    }

    public void setCuisineType(String cuisineType) {
        this.cuisineType = InputValidator.requireNonBlank(cuisineType, "Cuisine type");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = InputValidator.requireNonBlank(description, "Brand description");
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return name + " (" + cuisineType + ")";
    }
}
