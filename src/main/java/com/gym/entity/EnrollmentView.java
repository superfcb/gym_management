package com.gym.entity;

import java.time.LocalDateTime;

/**
 * 预约明细（联表查询结果），用于管理员预约管理界面。
 */
public class EnrollmentView {

    private long id;
    private long memberId;
    private String memberName;
    private long courseId;
    private String courseName;
    private LocalDateTime enrollDate;
    private String status;

    public EnrollmentView() {
    }

    public EnrollmentView(long id, long memberId, String memberName, long courseId,
                          String courseName, LocalDateTime enrollDate, String status) {
        this.id = id;
        this.memberId = memberId;
        this.memberName = memberName;
        this.courseId = courseId;
        this.courseName = courseName;
        this.enrollDate = enrollDate;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getMemberId() {
        return memberId;
    }

    public void setMemberId(long memberId) {
        this.memberId = memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public long getCourseId() {
        return courseId;
    }

    public void setCourseId(long courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public LocalDateTime getEnrollDate() {
        return enrollDate;
    }

    public void setEnrollDate(LocalDateTime enrollDate) {
        this.enrollDate = enrollDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
