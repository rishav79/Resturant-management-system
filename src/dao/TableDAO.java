package dao;

import db.DBConnection;
import models.Table;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TableDAO {

    public List<Table> getAllTables() {
        List<Table> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_tables ORDER BY table_number";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Table(rs.getInt("id"), rs.getInt("table_number"),
                        rs.getInt("capacity"), rs.getString("status")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Table> getAvailableTables() {
        List<Table> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_tables WHERE status='available' ORDER BY table_number";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Table(rs.getInt("id"), rs.getInt("table_number"),
                        rs.getInt("capacity"), rs.getString("status")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean addTable(int tableNumber, int capacity) {
        String sql = "INSERT INTO restaurant_tables (table_number, capacity) VALUES (?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, tableNumber);
            ps.setInt(2, capacity);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateStatus(int tableId, String status) {
        String sql = "UPDATE restaurant_tables SET status=? WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, tableId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteTable(int id) {
        String sql = "DELETE FROM restaurant_tables WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
