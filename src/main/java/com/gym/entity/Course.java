package com.gym.entity;

/**
 * 课程实体，对应 course 表。
 */
public class Course {

    private long id;
    private String name;
    private String description;
    private String schedule;
    private int capacity;
    private int enrolledCount;

    public Course() {
    }

    public Course(long id, String name, String description, String schedule, int capacity) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.schedule = schedule;
        this.capacity = capacity;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSchedule() {
        return schedule;
    }

    public void setSchedule(String schedule) {
        this.schedule = schedule;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getEnrolledCount() {
        return enrolledCount;
    }

    public void setEnrolledCount(int enrolledCount) {
        this.enrolledCount = enrolledCount;
    }

    /**
     * 剩余名额（不存在负数）。
     */
    public int getRemaining() {
        return Math.max(0, capacity - enrolledCount);
    }

    /**
     * 是否已满员。
     */
    public boolean isFull() {
        return enrolledCount >= capacity;
    }
}
