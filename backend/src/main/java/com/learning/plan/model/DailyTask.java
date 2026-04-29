package com.learning.plan.model;

import java.time.LocalDate;

public class DailyTask {
    private Long id;
    private Long planId;
    private LocalDate taskDate;
    private TaskStatus status;
    private int plannedLessons;
    private int completedLessons;
    private int carriedOverLessons;
    private boolean isToday;
    private LocalDate createdAt;
    private LocalDate updatedAt;

    public DailyTask() {
        this.status = TaskStatus.PENDING;
        this.createdAt = LocalDate.now();
        this.updatedAt = LocalDate.now();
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

    public LocalDate getTaskDate() {
        return taskDate;
    }

    public void setTaskDate(LocalDate taskDate) {
        this.taskDate = taskDate;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public int getPlannedLessons() {
        return plannedLessons;
    }

    public void setPlannedLessons(int plannedLessons) {
        this.plannedLessons = plannedLessons;
    }

    public int getCompletedLessons() {
        return completedLessons;
    }

    public void setCompletedLessons(int completedLessons) {
        this.completedLessons = completedLessons;
    }

    public int getCarriedOverLessons() {
        return carriedOverLessons;
    }

    public void setCarriedOverLessons(int carriedOverLessons) {
        this.carriedOverLessons = carriedOverLessons;
    }

    public boolean isToday() {
        return isToday;
    }

    public void setToday(boolean today) {
        isToday = today;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDate getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDate updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getTotalRequired() {
        return plannedLessons + carriedOverLessons;
    }
}
