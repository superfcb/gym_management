package com.gym.dao;

import com.gym.entity.Course;
import com.gym.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 课程数据访问对象。
 */
public class CourseDao {

    public List<Course> findAll(String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT c.id, c.name, c.description, c.schedule, c.capacity, "
                        + "(SELECT COUNT(*) FROM `enrollments` e "
                        + "WHERE e.course_id = c.id AND e.status = '已报名') AS enrolled "
                        + "FROM `course` c");
        boolean hasKeyword = keyword != null && keyword.trim().length() > 0;
        if (hasKeyword) {
            sql.append(" WHERE (c.name LIKE ? OR c.description LIKE ? OR c.schedule LIKE ?)");
        }
        sql.append(" ORDER BY c.id");

        List<Course> list = new ArrayList<Course>();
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

    public Course findById(long id) throws SQLException {
        String sql = "SELECT c.id, c.name, c.description, c.schedule, c.capacity, "
                + "(SELECT COUNT(*) FROM `enrollments` e "
                + "WHERE e.course_id = c.id AND e.status = '已报名') AS enrolled "
                + "FROM `course` c WHERE c.id = ?";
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

    public long insert(Course course) throws SQLException {
        String sql = "INSERT INTO `course` (name, description, schedule, capacity) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, course.getName());
            ps.setString(2, course.getDescription());
            ps.setString(3, course.getSchedule());
            ps.setInt(4, course.getCapacity());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        return 0L;
    }

    public int update(Course course) throws SQLException {
        String sql = "UPDATE `course` SET name = ?, description = ?, schedule = ?, capacity = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getName());
            ps.setString(2, course.getDescription());
            ps.setString(3, course.getSchedule());
            ps.setInt(4, course.getCapacity());
            ps.setLong(5, course.getId());
            return ps.executeUpdate();
        }
    }

    public int delete(long id) throws SQLException {
        String sql = "DELETE FROM `course` WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        }
    }

    /**
     * 在事务中锁定课程行并返回容量，用于报名时防止并发超卖。
     */
    public Integer findCapacityForUpdate(Connection conn, long courseId) throws SQLException {
        String sql = "SELECT capacity FROM `course` WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                int capacity = rs.getInt("capacity");
                // 课程存在但容量为 NULL 时返回 -1，与“课程不存在”区分开
                return rs.wasNull() ? Integer.valueOf(-1) : Integer.valueOf(capacity);
            }
        }
    }

    private Course map(ResultSet rs) throws SQLException {
        Course course = new Course();
        course.setId(rs.getLong("id"));
        course.setName(rs.getString("name"));
        course.setDescription(rs.getString("description"));
        course.setSchedule(rs.getString("schedule"));
        course.setCapacity(rs.getInt("capacity"));
        course.setEnrolledCount(rs.getInt("enrolled"));
        return course;
    }
}
