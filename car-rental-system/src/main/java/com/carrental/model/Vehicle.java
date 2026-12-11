package com.carrental.model;

public abstract class Vehicle {
    private final int id;
    private final String brand;
    private final String model;
    private final String type;
    private final String fuelType;
    private final int seats;
    private final double baseRate;
    private boolean available;

    public Vehicle(int id, String brand, String model, String type,
                   String fuelType, int seats, double baseRate, boolean available) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.type = type;
        this.fuelType = fuelType;
        this.seats = seats;
        this.baseRate = baseRate;
        this.available = available;
    }

    // Polymorphic pricing calculation implemented by concrete vehicle subclasses
    public abstract double calculateRentalCost(int days);

    // Human-readable pricing rule description for UI transparency
    public abstract String getPricingRule();

    public int getId() { return id; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public String getType() { return type; }
    public String getFuelType() { return fuelType; }
    public int getSeats() { return seats; }
    public double getBaseRate() { return baseRate; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
