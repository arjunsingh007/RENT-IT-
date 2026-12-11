package com.carrental.model;

public class SUV extends Vehicle {
    private static final double INSURANCE_SURCHARGE_PER_DAY = 15.0;

    public SUV(int id, String brand, String model, String fuelType,
               int seats, double baseRate, boolean available) {
        super(id, brand, model, "SUV", fuelType, seats, baseRate, available);
    }

    @Override
    public double calculateRentalCost(int days) {
        return (getBaseRate() + INSURANCE_SURCHARGE_PER_DAY) * days;
    }

    @Override
    public String getPricingRule() {
        return "+$15/day all-terrain insurance";
    }
}
