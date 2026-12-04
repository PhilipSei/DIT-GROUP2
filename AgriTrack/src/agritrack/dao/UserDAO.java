package agritrack.dao;

import agritrack.model.Admin;
import agritrack.model.FarmManager;
import agritrack.model.FieldOfficer;
import agritrack.model.LogisticsOfficer;
import agritrack.model.User;
import agritrack.model.Viewer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User findByUsername(String username, String password) throws SQLException {
        String sql = "SELECT id, username, full_name, role FROM users " +
                "WHERE username = ? AND password = ? AND is_active = TRUE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return createUser(rs.getInt("id"), rs.getString("username"),
                            rs.getString("full_name"), rs.getString("role"));
                }
            }
        }
        return null;
    }

    // Each row: id, username, full name, role, active (Yes/No)
    public List<Object[]> findAll() throws SQLException {
        String sql = "SELECT id, username, full_name, role, is_active FROM users ORDER BY id";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("role"),
                        rs.getBoolean("is_active") ? "Yes" : "No"});
            }
        }
        return rows;
    }

    public void add(String username, String password, String fullName, String role) throws SQLException {
        String sql = "INSERT INTO users (username, password, full_name, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, fullName);
            stmt.setString(4, role);
            stmt.executeUpdate();
        }
    }

    public void setActive(int id, boolean active) throws SQLException {
        String sql = "UPDATE users SET is_active = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, active);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    // Converts the role text in the database into the matching model class
    private User createUser(int id, String username, String fullName, String role) {
        switch (role) {
            case "ADMIN":         return new Admin(id, username, fullName);
            case "FARM_MANAGER":  return new FarmManager(id, username, fullName);
            case "FIELD_OFFICER": return new FieldOfficer(id, username, fullName);
            case "LOGISTICS":     return new LogisticsOfficer(id, username, fullName);
            case "VIEWER":        return new Viewer(id, username, fullName);
            default:              return null;
        }
    }
}