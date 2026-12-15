package com.gym.service;

import com.gym.dao.CourseDao;
import com.gym.dao.EnrollmentDao;
import com.gym.entity.Course;
import com.gym.entity.EnrollmentView;
import com.gym.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 课程预约业务。
 */
public class EnrollmentService {

    private final EnrollmentDao enrollmentDao = new EnrollmentDao();
    private final CourseDao courseDao = new CourseDao();

    /**
     * 报名课程：事务内锁定课程、检查重复报名与剩余名额，再写入预约记录。
     */
    public void enroll(long memberId, long courseId) throws ServiceException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            Integer capacity = courseDao.findCapacityForUpdate(conn, courseId);
            if (capacity == null) {
                throw new ServiceException("课程不存在或已被删除");
            }
            if (capacity.intValue() < 0) {
                throw new ServiceException("该课程尚未设置报名人数上限，暂不能报名");
            }
            if (enrollmentDao.existsActive(conn, memberId, courseId)) {
                throw new ServiceException("您已经报名过该课程，请勿重复报名");
            }
            int enrolled = enrollmentDao.countActive(conn, courseId);
            if (enrolled >= capacity.intValue()) {
                throw new ServiceException("该课程报名人数已满（容量 " + capacity + " 人）");
            }
            enrollmentDao.insert(conn, memberId, courseId);
            conn.commit();
        } catch (ServiceException e) {
            rollback(conn);
            throw e;
        } catch (SQLException e) {
            rollback(conn);
            throw new ServiceException("报名失败：" + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                    // 忽略连接复位异常
                }
            }
            DBUtil.closeQuietly(conn);
        }
    }

    public void cancel(long memberId, long courseId) throws ServiceException {
        try {
            if (!enrollmentDao.cancelByCourse(memberId, courseId)) {
                throw new ServiceException("未找到可取消的报名记录");
            }
        } catch (SQLException e) {
            throw new ServiceException("取消报名失败：" + e.getMessage(), e);
        }
    }

    public void delete(long enrollmentId) throws ServiceException {
        try {
            if (!enrollmentDao.delete(enrollmentId)) {
                throw new ServiceException("预约记录不存在或已被删除");
            }
        } catch (SQLException e) {
            throw new ServiceException("删除预约失败：" + e.getMessage(), e);
        }
    }

    public List<Course> listMine(long memberId) throws ServiceException {
        try {
            return enrollmentDao.findMyCourses(memberId);
        } catch (SQLException e) {
            throw new ServiceException("查询我的课程失败：" + e.getMessage(), e);
        }
    }

    public List<EnrollmentView> listAll() throws ServiceException {
        try {
            return enrollmentDao.findAll();
        } catch (SQLException e) {
            throw new ServiceException("查询预约记录失败：" + e.getMessage(), e);
        }
    }

    private void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // 忽略回滚异常
            }
        }
    }
}
