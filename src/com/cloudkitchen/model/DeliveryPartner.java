package com.cloudkitchen.model;

import com.cloudkitchen.util.InputValidator;

/**
 * Represents a delivery rider who picks up and delivers orders.
 */
public class DeliveryPartner extends User {
    private static final long serialVersionUID = 1L;

    private String vehicleType;
    private double distanceFromKitchenKm;
    private int activeOrdersCount;
    private boolean available;

    public DeliveryPartner(String id, String name, String phone, String vehicleType, double distanceFromKitchenKm) {
        super(id, name, phone);
        setVehicleType(vehicleType);
        setDistanceFromKitchenKm(distanceFromKitchenKm);
        this.activeOrdersCount = 0;
        this.available = true;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = InputValidator.requireNonBlank(vehicleType, "Vehicle type");
    }

    public double getDistanceFromKitchenKm() {
        return distanceFromKitchenKm;
    }

    public void setDistanceFromKitchenKm(double distanceFromKitchenKm) {
        this.distanceFromKitchenKm = InputValidator.requireNonNegative(distanceFromKitchenKm, "Distance from kitchen");
    }

    public int getActiveOrdersCount() {
        return activeOrdersCount;
    }

    public void incrementActiveOrders() {
        this.activeOrdersCount++;
    }

    public void decrementActiveOrders() {
        if (this.activeOrdersCount > 0) {
            this.activeOrdersCount--;
        }
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String getRole() {
        return "Delivery Partner (" + vehicleType + ")";
    }

    @Override
    public String toString() {
        return getName() + " [" + vehicleType + ", " + String.format("%.1f km", distanceFromKitchenKm)
                + ", Active: " + activeOrdersCount + "]";
    }
}
