package com.gym.service;

import com.gym.dao.CourseDao;
import com.gym.dao.EnrollmentDao;
import com.gym.entity.Course;
import com.gym.util.TextUtil;

import java.sql.SQLException;
import java.util.List;

/**
 * 课程管理业务。
 */
public class CourseService {

    private final CourseDao courseDao = new CourseDao();
    private final EnrollmentDao enrollmentDao = new EnrollmentDao();

    public List<Course> list(String keyword) throws ServiceException {
        try {
            return courseDao.findAll(keyword);
        } catch (SQLException e) {
            throw new ServiceException("查询课程失败：" + e.getMessage(), e);
        }
    }

    public void create(Course course) throws ServiceException {
        validate(course);
        try {
            course.setId(courseDao.insert(course));
        } catch (SQLException e) {
            throw new ServiceException("新增课程失败：" + e.getMessage(), e);
        }
    }

    public void update(Course course) throws ServiceException {
        validate(course);
        try {
            int enrolled = enrollmentDao.countActiveByCourse(course.getId());
            if (course.getCapacity() < enrolled) {
                throw new ServiceException("课程容量不能小于当前已报名人数（" + enrolled + " 人）");
            }
            if (courseDao.update(course) == 0) {
                throw new ServiceException("课程不存在或已被删除");
            }
        } catch (SQLException e) {
            throw new ServiceException("修改课程失败：" + e.getMessage(), e);
        }
    }

    public void delete(long id) throws ServiceException {
        try {
            if (enrollmentDao.countActiveByCourse(id) > 0) {
                throw new ServiceException("该课程仍有生效中的报名，不能直接删除；请先处理相关预约");
            }
            if (enrollmentDao.countByCourse(id) > 0) {
                enrollmentDao.deleteCancelledByCourse(id);
            }
            if (courseDao.delete(id) == 0) {
                throw new ServiceException("课程不存在或已被删除");
            }
        } catch (SQLException e) {
            throw new ServiceException("删除课程失败：" + e.getMessage(), e);
        }
    }

    private void validate(Course course) throws ServiceException {
        if (TextUtil.isBlank(course.getName())) {
            throw new ServiceException("课程名称不能为空");
        }
        if (course.getCapacity() < 0) {
            throw new ServiceException("课程容量不能为负数");
        }
        course.setName(course.getName().trim());
        course.setDescription(TextUtil.trimToNull(course.getDescription()));
        course.setSchedule(TextUtil.trimToNull(course.getSchedule()));
    }
}
