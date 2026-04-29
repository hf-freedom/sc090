package com.learning.plan.model;

public class LearningStatistics {
    private Long planId;
    private double totalCompletionRate;
    private double todayCompletionRate;
    private int currentStreak;
    private int longestStreak;
    private int remainingLessons;
    private int completedLessons;
    private int delayedDays;
    private ReminderStatus reminderStatus;
    private String statusDescription;

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public double getTotalCompletionRate() {
        return totalCompletionRate;
    }

    public void setTotalCompletionRate(double totalCompletionRate) {
        this.totalCompletionRate = totalCompletionRate;
    }

    public double getTodayCompletionRate() {
        return todayCompletionRate;
    }

    public void setTodayCompletionRate(double todayCompletionRate) {
        this.todayCompletionRate = todayCompletionRate;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public int getLongestStreak() {
        return longestStreak;
    }

    public void setLongestStreak(int longestStreak) {
        this.longestStreak = longestStreak;
    }

    public int getRemainingLessons() {
        return remainingLessons;
    }

    public void setRemainingLessons(int remainingLessons) {
        this.remainingLessons = remainingLessons;
    }

    public int getCompletedLessons() {
        return completedLessons;
    }

    public void setCompletedLessons(int completedLessons) {
        this.completedLessons = completedLessons;
    }

    public int getDelayedDays() {
        return delayedDays;
    }

    public void setDelayedDays(int delayedDays) {
        this.delayedDays = delayedDays;
    }

    public ReminderStatus getReminderStatus() {
        return reminderStatus;
    }

    public void setReminderStatus(ReminderStatus reminderStatus) {
        this.reminderStatus = reminderStatus;
    }

    public String getStatusDescription() {
        return statusDescription;
    }

    public void setStatusDescription(String statusDescription) {
        this.statusDescription = statusDescription;
    }
}
