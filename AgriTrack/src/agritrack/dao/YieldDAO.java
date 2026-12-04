package agritrack.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class YieldDAO {

    // Each row: id, farm name, crop, quantity, harvest date, recorded by
    public List<Object[]> findAll() throws SQLException {
        String sql = "SELECT y.id, f.name, y.crop, y.quantity_kg, y.harvest_date, y.recorded_by " +
                "FROM yields y JOIN farms f ON f.id = y.farm_id " +
                "ORDER BY y.harvest_date DESC, y.id DESC";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("crop"),
                        rs.getDouble("quantity_kg"),
                        rs.getDate("harvest_date").toLocalDate().toString(),
                        rs.getString("recorded_by")});
            }
        }
        return rows;
    }

    // Each row: farm name, number of yields, total kg
    public List<Object[]> totalsPerFarm() throws SQLException {
        String sql = "SELECT f.name, COUNT(y.id), COALESCE(SUM(y.quantity_kg), 0) " +
                "FROM farms f LEFT JOIN yields y ON y.farm_id = f.id " +
                "GROUP BY f.id, f.name ORDER BY f.name";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getString(1),
                        rs.getInt(2),
                        rs.getDouble(3)});
            }
        }
        return rows;
    }

    public double totalKg() throws SQLException {
        String sql = "SELECT COALESCE(SUM(quantity_kg), 0) FROM yields";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            rs.next();
            return rs.getDouble(1);
        }
    }

    public void add(int farmId, String crop, double kg, LocalDate harvestDate, String recordedBy)
            throws SQLException {
        String sql = "INSERT INTO yields (farm_id, crop, quantity_kg, harvest_date, recorded_by) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, farmId);
            stmt.setString(2, crop);
            stmt.setDouble(3, kg);
            stmt.setDate(4, Date.valueOf(harvestDate));
            stmt.setString(5, recordedBy);
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM yields WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}