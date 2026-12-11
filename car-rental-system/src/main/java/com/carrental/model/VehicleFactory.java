package com.carrental.model;

public class VehicleFactory {
    public static Vehicle createVehicle(int id, String brand, String model, String type,
                                        String fuelType, int seats, double baseRate, boolean available) {
        return switch (type.toUpperCase()) {
            case "HATCHBACK" -> new Hatchback(id, brand, model, fuelType, seats, baseRate, available);
            case "SEDAN" -> new Sedan(id, brand, model, fuelType, seats, baseRate, available);
            case "SUV" -> new SUV(id, brand, model, fuelType, seats, baseRate, available);
            case "LUXURY" -> new Luxury(id, brand, model, fuelType, seats, baseRate, available);
            default -> throw new IllegalArgumentException("Unsupported vehicle category: " + type);
        };
    }
}
