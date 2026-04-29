package com.learning.plan.model;

import java.time.LocalDate;

public class DelayRecord {
    private Long id;
    private Long planId;
    private Long taskId;
    private LocalDate taskDate;
    private int delayedLessons;
    private LocalDate createdAt;
    private String reason;

    public DelayRecord() {
        this.createdAt = LocalDate.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public LocalDate getTaskDate() {
        return taskDate;
    }

    public void setTaskDate(LocalDate taskDate) {
        this.taskDate = taskDate;
    }

    public int getDelayedLessons() {
        return delayedLessons;
    }

    public void setDelayedLessons(int delayedLessons) {
        this.delayedLessons = delayedLessons;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
