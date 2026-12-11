package com.carrental.service;

import com.carrental.dao.BookingDAO;
import com.carrental.dao.VehicleDAO;
import com.carrental.model.Booking;
import com.carrental.model.Vehicle;
import com.carrental.model.VehicleFactory;
import com.carrental.util.DBConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RentalService {
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    // Auto-initializes database schema & sample fleet on startup (ideal for cloud deployments)
    public void initDatabase() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS vehicles (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    brand VARCHAR(50) NOT NULL,
                    model VARCHAR(50) NOT NULL,
                    type ENUM('HATCHBACK', 'SEDAN', 'SUV', 'LUXURY') NOT NULL,
                    fuel_type VARCHAR(20) NOT NULL,
                    seats INT NOT NULL,
                    base_rate DOUBLE NOT NULL,
                    available BOOLEAN DEFAULT TRUE
                )
            """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS bookings (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    vehicle_id INT NOT NULL,
                    customer_name VARCHAR(100) NOT NULL,
                    customer_email VARCHAR(100) NOT NULL,
                    customer_phone VARCHAR(25) NOT NULL,
                    days INT NOT NULL,
                    total_cost DOUBLE NOT NULL,
                    status ENUM('ACTIVE', 'RETURNED') DEFAULT 'ACTIVE',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE
                )
            """);
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM vehicles")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.execute("""
                        INSERT INTO vehicles (brand, model, type, fuel_type, seats, base_rate, available) VALUES
                        ('Maruti', 'Swift ZXi', 'HATCHBACK', 'Petrol', 5, 35.0, TRUE),
                        ('Hyundai', 'i20 N-Line', 'HATCHBACK', 'Petrol', 5, 42.0, TRUE),
                        ('Honda', 'City ZX', 'SEDAN', 'Hybrid', 5, 58.0, TRUE),
                        ('Toyota', 'Camry', 'SEDAN', 'Hybrid', 5, 75.0, TRUE),
                        ('Toyota', 'Fortuner 4x4', 'SUV', 'Diesel', 7, 95.0, TRUE),
                        ('Mahindra', 'XUV700 AX7', 'SUV', 'Diesel', 7, 82.0, TRUE),
                        ('BMW', '5 Series 530i', 'LUXURY', 'Petrol', 5, 165.0, TRUE),
                        ('Mercedes-Benz', 'E-Class E350', 'LUXURY', 'Petrol', 5, 180.0, TRUE)
                    """);
                }
            }
            System.out.println("MySQL database verified and ready.");
        } catch (SQLException e) {
            System.err.println("Database startup notice: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getAllVehiclesWithRules() throws SQLException {
        List<Vehicle> vehicles = vehicleDAO.findAll();
        return vehicles.stream().map(v -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", v.getId());
            item.put("brand", v.getBrand());
            item.put("model", v.getModel());
            item.put("type", v.getType());
            item.put("fuelType", v.getFuelType());
            item.put("seats", v.getSeats());
            item.put("baseRate", v.getBaseRate());
            item.put("available", v.isAvailable());
            item.put("pricingRule", v.getPricingRule());
            return item;
        }).toList();
    }

    public void addVehicle(String brand, String model, String type, String fuelType, int seats, double baseRate) throws SQLException {
        if (brand == null || brand.isBlank() || model == null || model.isBlank()) {
            throw new IllegalArgumentException("Brand and model are required.");
        }
        if (baseRate <= 0 || seats <= 0) {
            throw new IllegalArgumentException("Seats and daily rate must be positive.");
        }
        // Validate category via VehicleFactory
        VehicleFactory.createVehicle(0, brand, model, type, fuelType, seats, baseRate, true);
        vehicleDAO.addVehicle(brand.trim(), model.trim(), type.trim(), fuelType.trim(), seats, baseRate);
    }

    public Map<String, Object> calculateQuote(int vehicleId, int days) throws SQLException {
        if (days <= 0) throw new IllegalArgumentException("Rental duration must be at least 1 day.");
        Vehicle vehicle = vehicleDAO.findById(vehicleId);
        if (vehicle == null) throw new IllegalArgumentException("Selected vehicle was not found.");

        double total = Math.round(vehicle.calculateRentalCost(days) * 100.0) / 100.0;
        return Map.of(
            "totalCost", total,
            "baseRate", vehicle.getBaseRate(),
            "days", days,
            "rule", vehicle.getPricingRule()
        );
    }

    public double bookVehicle(int vehicleId, String name, String email, String phone, int days) throws SQLException {
        if (days <= 0) throw new IllegalArgumentException("Rental days must be at least 1.");
        if (name == null || name.isBlank() || email == null || email.isBlank() || phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("All customer contact fields are required.");
        }

        Vehicle vehicle = vehicleDAO.findById(vehicleId);
        if (vehicle == null) throw new IllegalArgumentException("Vehicle not found.");
        if (!vehicle.isAvailable()) throw new IllegalStateException("This vehicle is currently booked.");

        double totalCost = Math.round(vehicle.calculateRentalCost(days) * 100.0) / 100.0;

        // ACID transaction: insert booking and lock vehicle availability atomically
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                bookingDAO.create(conn, vehicleId, name.trim(), email.trim(), phone.trim(), days, totalCost);
                vehicleDAO.updateAvailability(conn, vehicleId, false);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
        return totalCost;
    }

    public List<Booking> getAllBookings() throws SQLException {
        return bookingDAO.findAll();
    }

    public void returnVehicle(int bookingId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Integer vehicleId = bookingDAO.markReturned(conn, bookingId);
                if (vehicleId == null) {
                    throw new IllegalArgumentException("Active booking not found.");
                }
                vehicleDAO.updateAvailability(conn, vehicleId, true);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
