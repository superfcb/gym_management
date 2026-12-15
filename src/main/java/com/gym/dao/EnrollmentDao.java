package com.gym.dao;

import com.gym.entity.Course;
import com.gym.entity.EnrollmentView;
import com.gym.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 课程预约数据访问对象。
 */
public class EnrollmentDao {

    /**
     * 查询某个会员“已报名”的课程。
     */
    public List<Course> findMyCourses(long memberId) throws SQLException {
        String sql = "SELECT c.id, c.name, c.description, c.schedule, c.capacity, "
                + "(SELECT COUNT(*) FROM `enrollments` e2 "
                + "WHERE e2.course_id = c.id AND e2.status = '已报名') AS enrolled "
                + "FROM `enrollments` e JOIN `course` c ON e.course_id = c.id "
                + "WHERE e.member_id = ? AND e.status = '已报名' ORDER BY c.id";
        List<Course> list = new ArrayList<Course>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Course course = new Course();
                    course.setId(rs.getLong("id"));
                    course.setName(rs.getString("name"));
                    course.setDescription(rs.getString("description"));
                    course.setSchedule(rs.getString("schedule"));
                    course.setCapacity(rs.getInt("capacity"));
                    course.setEnrolledCount(rs.getInt("enrolled"));
                    list.add(course);
                }
            }
        }
        return list;
    }

    /**
     * 管理员查看全部预约记录，数据来自视图 member_enroll_view。
     */
    public List<EnrollmentView> findAll() throws SQLException {
        String sql = "SELECT `enrollment_id` AS id, `member_id`, `member_name`, "
                + "`course_id`, `course_name`, `enroll_date`, `status` "
                + "FROM `member_enroll_view` ORDER BY `enrollment_id` DESC";
        List<EnrollmentView> list = new ArrayList<EnrollmentView>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                EnrollmentView view = new EnrollmentView();
                view.setId(rs.getLong("id"));
                view.setMemberId(rs.getLong("member_id"));
                view.setMemberName(rs.getString("member_name"));
                view.setCourseId(rs.getLong("course_id"));
                view.setCourseName(rs.getString("course_name"));
                Timestamp ts = rs.getTimestamp("enroll_date");
                if (ts != null) {
                    view.setEnrollDate(ts.toLocalDateTime());
                }
                view.setStatus(rs.getString("status"));
                list.add(view);
            }
        }
        return list;
    }

    public boolean existsActive(long memberId, long courseId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return existsActive(conn, memberId, courseId);
        }
    }

    public boolean existsActive(Connection conn, long memberId, long courseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM `enrollments` "
                + "WHERE member_id = ? AND course_id = ? AND status = '已报名'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, memberId);
            ps.setLong(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public int countActive(Connection conn, long courseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM `enrollments` WHERE course_id = ? AND status = '已报名'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public int countActive(long courseId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return countActive(conn, courseId);
        }
    }

    public int countByMember(long memberId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM `enrollments` WHERE member_id = ?";
        return count(sql, memberId);
    }

    public int countActiveByMember(long memberId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM `enrollments` WHERE member_id = ? AND status = '已报名'";
        return count(sql, memberId);
    }

    public int countByCourse(long courseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM `enrollments` WHERE course_id = ?";
        return count(sql, courseId);
    }

    public int countActiveByCourse(long courseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM `enrollments` WHERE course_id = ? AND status = '已报名'";
        return count(sql, courseId);
    }

    private int count(String sql, long id) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public int countActiveAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM `enrollments` WHERE status = '已报名'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * 在事务中插入报名记录。
     */
    public long insert(Connection conn, long memberId, long courseId) throws SQLException {
        String sql = "INSERT INTO `enrollments` (course_id, member_id, enroll_date, status) "
                + "VALUES (?, ?, NOW(), '已报名')";
        try (PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, courseId);
            ps.setLong(2, memberId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        return 0L;
    }

    /**
     * 会员取消预约：把记录状态改为“已取消”。
     */
    public boolean cancel(long enrollmentId, long memberId) throws SQLException {
        String sql = "UPDATE `enrollments` SET status = '已取消' "
                + "WHERE id = ? AND member_id = ? AND status = '已报名'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, enrollmentId);
            ps.setLong(2, memberId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * 按会员 + 课程取消预约，便于会员界面直接按选中课程操作。
     */
    public boolean cancelByCourse(long memberId, long courseId) throws SQLException {
        String sql = "UPDATE `enrollments` SET status = '已取消' "
                + "WHERE member_id = ? AND course_id = ? AND status = '已报名'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, memberId);
            ps.setLong(2, courseId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * 管理员删除预约记录。
     */
    public boolean delete(long enrollmentId) throws SQLException {
        String sql = "DELETE FROM `enrollments` WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, enrollmentId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * 删除某会员名下非生效的历史预约记录（已取消或状态为空）。
     */
    public int deleteCancelledByMember(long memberId) throws SQLException {
        String sql = "DELETE FROM `enrollments` "
                + "WHERE member_id = ? AND (status IS NULL OR status <> '已报名')";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, memberId);
            return ps.executeUpdate();
        }
    }

    /**
     * 删除某课程名下非生效的历史预约记录（已取消或状态为空）。
     */
    public int deleteCancelledByCourse(long courseId) throws SQLException {
        String sql = "DELETE FROM `enrollments` "
                + "WHERE course_id = ? AND (status IS NULL OR status <> '已报名')";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            return ps.executeUpdate();
        }
    }
}
