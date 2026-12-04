package agritrack.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FarmDAO {

    // One farm in a dropdown: keeps the id, shows the name
    public static class Option {
        private final int id;
        private final String name;

        public Option(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public List<Option> options() throws SQLException {
        List<Option> list = new ArrayList<>();
        String sql = "SELECT id, name FROM farms ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Option(rs.getInt("id"), rs.getString("name")));
            }
        }
        return list;
    }

    // Each row: id, name, location, crop, acres
    public List<Object[]> findAll() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT id, name, location, crop, acres FROM farms ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("location"),
                        rs.getString("crop"),
                        rs.getDouble("acres")});
            }
        }
        return rows;
    }

    public void add(String name, String location, String crop, double acres) throws SQLException {
        String sql = "INSERT INTO farms (name, location, crop, acres) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, location);
            stmt.setString(3, crop);
            stmt.setDouble(4, acres);
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM farms WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}