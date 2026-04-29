package com.learning.plan.model;

public enum ReminderStatus {
    NORMAL("正常"),
    MILD_DELAY("轻微延期"),
    SEVERE_DELAY("严重延期"),
    NEED_ADJUSTMENT("需要调整计划");

    private String description;

    ReminderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
