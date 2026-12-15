package com.gym.dao;

import com.gym.entity.Equipment;
import com.gym.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 器材数据访问对象。
 */
public class EquipmentDao {

    public List<Equipment> findAll(String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id, name, type, purchase_date, status FROM `equipment`");
        boolean hasKeyword = keyword != null && keyword.trim().length() > 0;
        if (hasKeyword) {
            sql.append(" WHERE (name LIKE ? OR type LIKE ? OR status LIKE ?)");
        }
        sql.append(" ORDER BY id");

        List<Equipment> list = new ArrayList<Equipment>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (hasKeyword) {
                String like = "%" + keyword.trim() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public Equipment findById(long id) throws SQLException {
        String sql = "SELECT id, name, type, purchase_date, status FROM `equipment` WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
                return null;
            }
        }
    }

    public long insert(Equipment equipment) throws SQLException {
        String sql = "INSERT INTO `equipment` (name, type, purchase_date, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, equipment.getName());
            ps.setString(2, equipment.getType());
            ps.setString(3, equipment.getPurchaseDate());
            ps.setString(4, equipment.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        return 0L;
    }

    public int update(Equipment equipment) throws SQLException {
        String sql = "UPDATE `equipment` SET name = ?, type = ?, purchase_date = ?, status = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, equipment.getName());
            ps.setString(2, equipment.getType());
            ps.setString(3, equipment.getPurchaseDate());
            ps.setString(4, equipment.getStatus());
            ps.setLong(5, equipment.getId());
            return ps.executeUpdate();
        }
    }

    public int delete(long id) throws SQLException {
        String sql = "DELETE FROM `equipment` WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        }
    }

    private Equipment map(ResultSet rs) throws SQLException {
        Equipment equipment = new Equipment();
        equipment.setId(rs.getLong("id"));
        equipment.setName(rs.getString("name"));
        equipment.setType(rs.getString("type"));
        equipment.setPurchaseDate(rs.getString("purchase_date"));
        equipment.setStatus(rs.getString("status"));
        return equipment;
    }
}
