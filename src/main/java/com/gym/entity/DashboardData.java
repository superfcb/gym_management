package com.gym.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理员概览页数据。
 */
public class DashboardData {

    private int memberCount;
    private int activeEnrollmentCount;
    private List<Course> courses = new ArrayList<Course>();
    private List<Equipment> equipments = new ArrayList<Equipment>();
    private List<EnrollmentView> recentEnrollments = new ArrayList<EnrollmentView>();

    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public int getActiveEnrollmentCount() {
        return activeEnrollmentCount;
    }

    public void setActiveEnrollmentCount(int activeEnrollmentCount) {
        this.activeEnrollmentCount = activeEnrollmentCount;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public void setCourses(List<Course> courses) {
        this.courses = courses;
    }

    public List<Equipment> getEquipments() {
        return equipments;
    }

    public void setEquipments(List<Equipment> equipments) {
        this.equipments = equipments;
    }

    public List<EnrollmentView> getRecentEnrollments() {
        return recentEnrollments;
    }

    public void setRecentEnrollments(List<EnrollmentView> recentEnrollments) {
        this.recentEnrollments = recentEnrollments;
    }
}
