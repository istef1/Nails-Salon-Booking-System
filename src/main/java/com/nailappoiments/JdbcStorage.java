package com.nailappoiments;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcStorage {

    public void createClient(String name, String phone, String ds) throws IOException {
        try (Connection conn = DriverManager.getConnection(ds)) {
            String sql = "INSERT INTO clients (name, phone) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, phone);
                ps.executeUpdate();
            }
        } catch (SQLException e) { throw new IOException(e); }
    }

    public void addFreeSlot(String day, String time, String ds) throws IOException {
        try (Connection conn = DriverManager.getConnection(ds)) {
            String sql = "INSERT INTO appointments (day, start_time, status) VALUES (?, ?, 'FREE')";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, day);
                ps.setString(2, time);
                ps.executeUpdate();
            }
        } catch (SQLException e) { throw new IOException(e); }
    }

    public void requestAppointment(String clientName, String day, String time, String keywords, String imagePath, String aiSug, String ds) throws IOException {
        try (Connection conn = DriverManager.getConnection(ds)) {
            String sql = "UPDATE appointments SET client_name = ?, keywords = ?, image_path = ?, ai_suggestion = ?, status = 'PENDING' WHERE day = ? AND start_time = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, clientName);
                ps.setString(2, keywords);
                ps.setString(3, imagePath);
                ps.setString(4, aiSug);
                ps.setString(5, day);
                ps.setString(6, time);
                ps.executeUpdate();
            }
        } catch (SQLException e) { throw new IOException(e); }
    }

    public void approveAppointment(String day, String time, String clientName, String ds) throws IOException {
        try (Connection conn = DriverManager.getConnection(ds)) {
            // 1. Aprobă programarea
            try (PreparedStatement ps = conn.prepareStatement("UPDATE appointments SET status = 'CONFIRMED' WHERE day = ? AND start_time = ?")) {
                ps.setString(1, day);
                ps.setString(2, time);
                ps.executeUpdate();
            }
            // 2. Crește loialitatea
            try (PreparedStatement ps = conn.prepareStatement("UPDATE clients SET appointment_count = appointment_count + 1 WHERE name = ?")) {
                ps.setString(1, clientName);
                ps.executeUpdate();
            }
        } catch (SQLException e) { throw new IOException(e); }
    }

    public boolean accountExists(String name, String ds) throws IOException {
        try (Connection conn = DriverManager.getConnection(ds)) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM clients WHERE name = ?")) {
                ps.setString(1, name);
                return ps.executeQuery().next();
            }
        } catch (SQLException e) { throw new IOException(e); }
    }
}