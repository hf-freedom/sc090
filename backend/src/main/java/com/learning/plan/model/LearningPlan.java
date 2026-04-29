package com.learning.plan.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LearningPlan {
    private Long id;
    private String name;
    private int totalLessons;
    private int dailyLessons;
    private LocalDate startDate;
    private LocalDate estimatedEndDate;
    private LocalDate actualEndDate;
    private int currentDailyLessons;
    private List<LocalDate> leaveDates = new ArrayList<>();
    private boolean isActive;

    public LearningPlan() {
        this.isActive = true;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getTotalLessons() {
        return totalLessons;
    }

    public void setTotalLessons(int totalLessons) {
        this.totalLessons = totalLessons;
    }

    public int getDailyLessons() {
        return dailyLessons;
    }

    public void setDailyLessons(int dailyLessons) {
        this.dailyLessons = dailyLessons;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEstimatedEndDate() {
        return estimatedEndDate;
    }

    public void setEstimatedEndDate(LocalDate estimatedEndDate) {
        this.estimatedEndDate = estimatedEndDate;
    }

    public LocalDate getActualEndDate() {
        return actualEndDate;
    }

    public void setActualEndDate(LocalDate actualEndDate) {
        this.actualEndDate = actualEndDate;
    }

    public int getCurrentDailyLessons() {
        return currentDailyLessons;
    }

    public void setCurrentDailyLessons(int currentDailyLessons) {
        this.currentDailyLessons = currentDailyLessons;
    }

    public List<LocalDate> getLeaveDates() {
        return leaveDates;
    }

    public void setLeaveDates(List<LocalDate> leaveDates) {
        this.leaveDates = leaveDates;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
