package com.example.hospital.services;

import com.example.hospital.config.DatabaseConfig;
import com.example.hospital.models.User;
import com.example.hospital.enums.UserRole;
import com.example.hospital.utils.AlertUtils;

import java.sql.*;

public class AuthService {

    public User login(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setRole(UserRole.valueOf(rs.getString("role").toUpperCase()));
                user.setFullName(rs.getString("full_name"));
                user.setEmail(rs.getString("email"));
                user.setPhone(rs.getString("phone"));
                user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

                return user;
            }
        } catch (SQLException e) {
            AlertUtils.showError("Database Error", "Error accessing database: " + e.getMessage());
        }

        return null;
    }

    public boolean register(User user) {
        // SIMPLIFIED QUERY - Only essential fields
        String query = "INSERT INTO users (username, password, email, role, full_name, phone) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getRole().name());
            pstmt.setString(5, user.getFullName());
            pstmt.setString(6, user.getPhone());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                AlertUtils.showSuccess("Success", "Account created successfully!");
                return true;
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // Duplicate entry
                AlertUtils.showError("Registration Failed", "Username or email already exists!");
            } else {
                AlertUtils.showError("Database Error", "Error registering user: " + e.getMessage());
            }
            return false;
        }

        return false;
    }

    public boolean checkUsernameExists(String username) {
        String query = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}