package com.gym.service;

import com.gym.dao.CourseDao;
import com.gym.dao.EnrollmentDao;
import com.gym.dao.EquipmentDao;
import com.gym.dao.MemberDao;
import com.gym.entity.DashboardData;
import com.gym.entity.EnrollmentView;

import java.sql.SQLException;
import java.util.List;

/**
 * 管理员概览页统计业务。
 */
public class DashboardService {

    private final MemberDao memberDao = new MemberDao();
    private final CourseDao courseDao = new CourseDao();
    private final EquipmentDao equipmentDao = new EquipmentDao();
    private final EnrollmentDao enrollmentDao = new EnrollmentDao();

    public DashboardData load() throws ServiceException {
        try {
            DashboardData data = new DashboardData();
            data.setMemberCount(memberDao.countAll());
            data.setCourses(courseDao.findAll(""));
            data.setEquipments(equipmentDao.findAll(""));
            data.setActiveEnrollmentCount(enrollmentDao.countActiveAll());
            List<EnrollmentView> all = enrollmentDao.findAll();
            if (all.size() > 6) {
                all = all.subList(0, 6);
            }
            data.setRecentEnrollments(all);
            return data;
        } catch (SQLException e) {
            throw new ServiceException("加载概览数据失败：" + e.getMessage(), e);
        }
    }
}
