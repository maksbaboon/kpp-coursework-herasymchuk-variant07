package com.waste.server.dao;

import com.waste.server.model.RemovalRequest;
import com.waste.server.model.RequestState;
import com.waste.server.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RemovalRequestDao {

    public RemovalRequest add(RemovalRequest req) throws SQLException {
        String sql = "INSERT INTO removal_requests (site_id, state, fill_level, sanitary_risk, overdue_score, integral_index, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, req.getSiteId());
            ps.setString(2, req.getState().name());
            ps.setDouble(3, req.getFillLevel());
            ps.setDouble(4, req.getSanitaryRisk());
            ps.setDouble(5, req.getOverdueScore());
            ps.setDouble(6, req.getIntegralIndex());
            ps.setString(7, req.getCreatedAt());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    req.setId(rs.getLong(1));
                }
            }
        }
        return req;
    }

    public List<RemovalRequest> getAll() throws SQLException {
        List<RemovalRequest> list = new ArrayList<>();
        String sql = "SELECT id, site_id, state, fill_level, sanitary_risk, overdue_score, integral_index, created_at FROM removal_requests ORDER BY id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public RemovalRequest getById(long id) throws SQLException {
        String sql = "SELECT id, site_id, state, fill_level, sanitary_risk, overdue_score, integral_index, created_at FROM removal_requests WHERE id = ?";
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

    public boolean update(RemovalRequest req) throws SQLException {
        String sql = "UPDATE removal_requests SET site_id = ?, fill_level = ?, sanitary_risk = ?, overdue_score = ?, integral_index = ?, created_at = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, req.getSiteId());
            ps.setDouble(2, req.getFillLevel());
            ps.setDouble(3, req.getSanitaryRisk());
            ps.setDouble(4, req.getOverdueScore());
            ps.setDouble(5, req.getIntegralIndex());
            ps.setString(6, req.getCreatedAt());
            ps.setLong(7, req.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateState(long id, RequestState newState) throws SQLException {
        String sql = "UPDATE removal_requests SET state = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newState.name());
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long id) throws SQLException {
        String sql = "DELETE FROM removal_requests WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private RemovalRequest mapRow(ResultSet rs) throws SQLException {
        return new RemovalRequest(
            rs.getLong("id"),
            rs.getLong("site_id"),
            RequestState.fromString(rs.getString("state")),
            rs.getDouble("fill_level"),
            rs.getDouble("sanitary_risk"),
            rs.getDouble("overdue_score"),
            rs.getDouble("integral_index"),
            rs.getString("created_at")
        );
    }
}