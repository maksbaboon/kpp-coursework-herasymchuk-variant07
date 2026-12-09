package com.waste.server.dao;

import com.waste.server.model.Trip;
import com.waste.server.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TripDao {

    public Trip add(Trip trip) throws SQLException {
        String sql = "INSERT INTO trips (request_id, vehicle_id, scheduled_date, driver_name) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, trip.getRequestId());
            ps.setLong(2, trip.getVehicleId());
            ps.setString(3, trip.getScheduledDate());
            ps.setString(4, trip.getDriverName());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    trip.setId(rs.getLong(1));
                }
            }
        }
        return trip;
    }

    public List<Trip> getAll() throws SQLException {
        List<Trip> list = new ArrayList<>();
        String sql = "SELECT id, request_id, vehicle_id, scheduled_date, driver_name FROM trips ORDER BY id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Trip getById(long id) throws SQLException {
        String sql = "SELECT id, request_id, vehicle_id, scheduled_date, driver_name FROM trips WHERE id = ?";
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

    public boolean update(Trip trip) throws SQLException {
        String sql = "UPDATE trips SET request_id = ?, vehicle_id = ?, scheduled_date = ?, driver_name = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, trip.getRequestId());
            ps.setLong(2, trip.getVehicleId());
            ps.setString(3, trip.getScheduledDate());
            ps.setString(4, trip.getDriverName());
            ps.setLong(5, trip.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long id) throws SQLException {
        String sql = "DELETE FROM trips WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Trip mapRow(ResultSet rs) throws SQLException {
        return new Trip(
            rs.getLong("id"),
            rs.getLong("request_id"),
            rs.getLong("vehicle_id"),
            rs.getString("scheduled_date"),
            rs.getString("driver_name")
        );
    }
}