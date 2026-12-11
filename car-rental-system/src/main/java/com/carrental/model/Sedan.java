package com.carrental.model;

public class Sedan extends Vehicle {
    public Sedan(int id, String brand, String model, String fuelType,
                 int seats, double baseRate, boolean available) {
        super(id, brand, model, "SEDAN", fuelType, seats, baseRate, available);
    }

    @Override
    public double calculateRentalCost(int days) {
        // Flat standard daily rate with zero extra surcharges
        return getBaseRate() * days;
    }

    @Override
    public String getPricingRule() {
        return "Standard flat daily rate";
    }
}
