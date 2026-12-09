package com.waste.server.dao;

import com.waste.server.model.ContainerSite;
import com.waste.server.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContainerSiteDao {

    public ContainerSite add(ContainerSite site) throws SQLException {
        String sql = "INSERT INTO container_sites (code, address, district, containers_count) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, site.getCode());
            ps.setString(2, site.getAddress());
            ps.setString(3, site.getDistrict());
            ps.setInt(4, site.getContainersCount());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    site.setId(rs.getLong(1));
                }
            }
        }
        return site;
    }

    public List<ContainerSite> getAll() throws SQLException {
        List<ContainerSite> list = new ArrayList<>();
        String sql = "SELECT id, code, address, district, containers_count FROM container_sites ORDER BY id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public ContainerSite getById(long id) throws SQLException {
        String sql = "SELECT id, code, address, district, containers_count FROM container_sites WHERE id = ?";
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

    public boolean update(ContainerSite site) throws SQLException {
        String sql = "UPDATE container_sites SET code = ?, address = ?, district = ?, containers_count = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, site.getCode());
            ps.setString(2, site.getAddress());
            ps.setString(3, site.getDistrict());
            ps.setInt(4, site.getContainersCount());
            ps.setLong(5, site.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long id) throws SQLException {
        String sql = "DELETE FROM container_sites WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private ContainerSite mapRow(ResultSet rs) throws SQLException {
        return new ContainerSite(
            rs.getLong("id"),
            rs.getString("code"),
            rs.getString("address"),
            rs.getString("district"),
            rs.getInt("containers_count")
        );
    }
}