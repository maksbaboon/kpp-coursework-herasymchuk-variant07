package com.waste.server.dao;

import com.waste.server.model.Vehicle;
import com.waste.server.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDao {

    public Vehicle add(Vehicle vehicle) throws SQLException {
        String sql = "INSERT INTO vehicles (plate_number, model, capacity_m3) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, vehicle.getPlateNumber());
            ps.setString(2, vehicle.getModel());
            ps.setDouble(3, vehicle.getCapacityM3());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    vehicle.setId(rs.getLong(1));
                }
            }
        }
        return vehicle;
    }

    public List<Vehicle> getAll() throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT id, plate_number, model, capacity_m3 FROM vehicles ORDER BY id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Vehicle getById(long id) throws SQLException {
        String sql = "SELECT id, plate_number, model, capacity_m3 FROM vehicles WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean update(Vehicle vehicle) throws SQLException {
        String sql = "UPDATE vehicles SET plate_number = ?, model = ?, capacity_m3 = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehicle.getPlateNumber());
            ps.setString(2, vehicle.getModel());
            ps.setDouble(3, vehicle.getCapacityM3());
            ps.setLong(4, vehicle.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long id) throws SQLException {
        String sql = "DELETE FROM vehicles WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Vehicle mapRow(ResultSet rs) throws SQLException {
        return new Vehicle(
            rs.getLong("id"),
            rs.getString("plate_number"),
            rs.getString("model"),
            rs.getDouble("capacity_m3")
        );
    }
}