package com.carrental.model;

public class Luxury extends Vehicle {
    private static final double LUXURY_TAX_MULTIPLIER = 1.18;

    public Luxury(int id, String brand, String model, String fuelType,
                  int seats, double baseRate, boolean available) {
        super(id, brand, model, "LUXURY", fuelType, seats, baseRate, available);
    }

    @Override
    public double calculateRentalCost(int days) {
        return (getBaseRate() * days) * LUXURY_TAX_MULTIPLIER;
    }

    @Override
    public String getPricingRule() {
        return "+18% premium concierge tax";
    }
}
