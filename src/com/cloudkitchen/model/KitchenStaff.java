package com.cloudkitchen.model;

import com.cloudkitchen.util.InputValidator;

/**
 * Represents kitchen personnel preparing orders across virtual brands.
 */
public class KitchenStaff extends User {
    private static final long serialVersionUID = 1L;

    private String station;

    public KitchenStaff(String id, String name, String phone, String station) {
        super(id, name, phone);
        setStation(station);
    }

    public String getStation() {
        return station;
    }

    public void setStation(String station) {
        this.station = InputValidator.requireNonBlank(station, "Kitchen station");
    }

    @Override
    public String getRole() {
        return "Kitchen Staff - " + station;
    }
}
