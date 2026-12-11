package com.carrental.dao;

import com.carrental.model.Booking;
import com.carrental.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {
    public void create(Connection conn, int vehicleId, String name, String email,
                       String phone, int days, double totalCost) throws SQLException {
        String sql = "INSERT INTO bookings (vehicle_id, customer_name, customer_email, customer_phone, days, total_cost, status) VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            ps.setString(2, name);
            ps.setString(3, email);
            ps.setString(4, phone);
            ps.setInt(5, days);
            ps.setDouble(6, totalCost);
            ps.executeUpdate();
        }
    }

    public List<Booking> findAll() throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        String sql = """
            SELECT b.id, b.vehicle_id, CONCAT(v.brand, ' ', v.model) AS vehicle_name,
                   b.customer_name, b.customer_email, b.customer_phone, b.days, b.total_cost, b.status
            FROM bookings b
            JOIN vehicles v ON b.vehicle_id = v.id
            ORDER BY b.id DESC
            """;
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                bookings.add(new Booking(
                    rs.getInt("id"),
                    rs.getInt("vehicle_id"),
                    rs.getString("vehicle_name"),
                    rs.getString("customer_name"),
                    rs.getString("customer_email"),
                    rs.getString("customer_phone"),
                    rs.getInt("days"),
                    rs.getDouble("total_cost"),
                    rs.getString("status")
                ));
            }
        }
        return bookings;
    }

    public Integer markReturned(Connection conn, int bookingId) throws SQLException {
        String selectSql = "SELECT vehicle_id FROM bookings WHERE id = ? AND status = 'ACTIVE'";
        Integer vehicleId = null;
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    vehicleId = rs.getInt("vehicle_id");
                }
            }
        }
        if (vehicleId != null) {
            try (PreparedStatement ps = conn.prepareStatement("UPDATE bookings SET status = 'RETURNED' WHERE id = ?")) {
                ps.setInt(1, bookingId);
                ps.executeUpdate();
            }
        }
        return vehicleId;
    }
}
