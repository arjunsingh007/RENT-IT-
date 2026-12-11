package com.carrental.model;

public class Hatchback extends Vehicle {
    public Hatchback(int id, String brand, String model, String fuelType,
                     int seats, double baseRate, boolean available) {
        super(id, brand, model, "HATCHBACK", fuelType, seats, baseRate, available);
    }

    @Override
    public double calculateRentalCost(int days) {
        double subtotal = getBaseRate() * days;
        // 10% eco-saver discount when booked for 5 or more days
        return days >= 5 ? subtotal * 0.90 : subtotal;
    }

    @Override
    public String getPricingRule() {
        return "10% discount for 5+ days";
    }
}
