package com.carrental.dao;

import com.carrental.model.Vehicle;
import com.carrental.model.VehicleFactory;
import com.carrental.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {
    public List<Vehicle> findAll() throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles ORDER BY id ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Vehicle findById(int id) throws SQLException {
        String sql = "SELECT * FROM vehicles WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public void addVehicle(String brand, String model, String type, String fuelType, int seats, double baseRate) throws SQLException {
        String sql = "INSERT INTO vehicles (brand, model, type, fuel_type, seats, base_rate, available) VALUES (?, ?, ?, ?, ?, ?, TRUE)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, brand);
            ps.setString(2, model);
            ps.setString(3, type.toUpperCase());
            ps.setString(4, fuelType);
            ps.setInt(5, seats);
            ps.setDouble(6, baseRate);
            ps.executeUpdate();
        }
    }

    public void updateAvailability(Connection conn, int id, boolean available) throws SQLException {
        String sql = "UPDATE vehicles SET available = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, available);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private Vehicle mapRow(ResultSet rs) throws SQLException {
        return VehicleFactory.createVehicle(
            rs.getInt("id"),
            rs.getString("brand"),
            rs.getString("model"),
            rs.getString("type"),
            rs.getString("fuel_type"),
            rs.getInt("seats"),
            rs.getDouble("base_rate"),
            rs.getBoolean("available")
        );
    }
}
