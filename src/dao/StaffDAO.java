package dao;

import db.DBConnection;
import models.Staff;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StaffDAO {

    public List<Staff> getAllStaff() {
        List<Staff> list = new ArrayList<>();
        String sql = "SELECT * FROM staff ORDER BY name";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Staff(rs.getInt("id"), rs.getString("name"), rs.getString("phone"),
                        rs.getString("role"), rs.getDouble("salary"), rs.getDate("join_date"),
                        rs.getBoolean("is_active")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean addStaff(Staff s) {
        String sql = "INSERT INTO staff (name, phone, role, salary, join_date) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getPhone());
            ps.setString(3, s.getRole());
            ps.setDouble(4, s.getSalary());
            ps.setDate(5, s.getJoinDate());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateStaff(Staff s) {
        String sql = "UPDATE staff SET name=?, phone=?, role=?, salary=?, is_active=? WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getPhone());
            ps.setString(3, s.getRole());
            ps.setDouble(4, s.getSalary());
            ps.setBoolean(5, s.isActive());
            ps.setInt(6, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteStaff(int id) {
        String sql = "DELETE FROM staff WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
