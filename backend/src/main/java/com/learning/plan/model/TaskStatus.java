package com.learning.plan.model;

public enum TaskStatus {
    PENDING("待完成"),
    PARTIAL("部分完成"),
    COMPLETED("已完成"),
    LEAVE("请假"),
    SKIPPED("跳过"),
    DELAYED("延期");

    private String description;

    TaskStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
