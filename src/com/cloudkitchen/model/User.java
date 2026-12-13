package com.cloudkitchen.model;

import com.cloudkitchen.util.InputValidator;
import java.io.Serializable;

/**
 * Abstract base class representing any system user in the Cloud Kitchen platform.
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private String phone;

    protected User(String id, String name, String phone) {
        this.id = InputValidator.requireNonBlank(id, "User ID");
        setName(name);
        setPhone(phone);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = InputValidator.requireNonBlank(name, "User name");
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = InputValidator.requireNonBlank(phone, "Phone number");
    }

    /**
     * Polymorphic method returning the user's role description.
     */
    public abstract String getRole();

    @Override
    public String toString() {
        return name + " (" + getRole() + ")";
    }
}
