package com.learning.plan.service;

import com.learning.plan.model.*;
import com.learning.plan.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class CheckInService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private TaskService taskService;

    public CheckInRecord checkIn(Long taskId, int completedLessons) {
        DailyTask task = dataStore.getTask(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        LocalDate today = LocalDate.now();
        if (task.getTaskDate().isAfter(today)) {
            throw new RuntimeException("不能提前完成未来任务");
        }

        if (task.getStatus() == TaskStatus.COMPLETED || 
            task.getStatus() == TaskStatus.SKIPPED || 
            task.getStatus() == TaskStatus.LEAVE) {
            throw new RuntimeException("该任务已完成或已跳过/请假，不能重复打卡");
        }

        int totalRequired = task.getTotalRequired();
        if (completedLessons < 0 || completedLessons > totalRequired) {
            throw new RuntimeException("完成数量必须在 0 到 " + totalRequired + " 之间");
        }

        int remainingLessons = totalRequired - completedLessons;

        if (completedLessons == totalRequired) {
            task.setStatus(TaskStatus.COMPLETED);
        } else if (completedLessons > 0) {
            task.setStatus(TaskStatus.PARTIAL);
        } else {
            task.setStatus(TaskStatus.DELAYED);
        }

        task.setCompletedLessons(completedLessons);
        task.setUpdatedAt(today);
        dataStore.saveTask(task);

        if (remainingLessons > 0) {
            taskService.carryOverToFutureTasks(task.getPlanId(), task.getTaskDate(), remainingLessons);
        }

        CheckInRecord record = new CheckInRecord();
        record.setId(dataStore.generateCheckInId());
        record.setTaskId(taskId);
        record.setPlanId(task.getPlanId());
        record.setTaskDate(task.getTaskDate());
        record.setCompletedLessons(completedLessons);
        record.setStatus(task.getStatus());

        dataStore.saveCheckInRecord(record);

        taskService.checkAndRescheduleIfNeeded(task.getPlanId());

        return record;
    }

    public CheckInRecord applyLeave(Long taskId) {
        DailyTask task = dataStore.getTask(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        if (task.getStatus() != TaskStatus.PENDING) {
            throw new RuntimeException("只能对待完成的任务申请请假");
        }

        task.setStatus(TaskStatus.LEAVE);
        task.setUpdatedAt(LocalDate.now());
        dataStore.saveTask(task);

        LearningPlan plan = dataStore.getPlan(task.getPlanId());
        if (plan != null) {
            plan.getLeaveDates().add(task.getTaskDate());
            plan.setEstimatedEndDate(plan.getEstimatedEndDate().plusDays(1));
            dataStore.savePlan(plan);
        }

        taskService.carryOverToFutureTasks(task.getPlanId(), task.getTaskDate(), task.getTotalRequired());

        CheckInRecord record = new CheckInRecord();
        record.setId(dataStore.generateCheckInId());
        record.setTaskId(taskId);
        record.setPlanId(task.getPlanId());
        record.setTaskDate(task.getTaskDate());
        record.setCompletedLessons(0);
        record.setStatus(TaskStatus.LEAVE);
        record.setRemark("请假，任务顺延");

        dataStore.saveCheckInRecord(record);

        return record;
    }

    public CheckInRecord skipTask(Long taskId) {
        DailyTask task = dataStore.getTask(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        if (task.getStatus() != TaskStatus.PENDING) {
            throw new RuntimeException("只能跳过待完成的任务");
        }

        task.setStatus(TaskStatus.SKIPPED);
        task.setUpdatedAt(LocalDate.now());
        dataStore.saveTask(task);

        taskService.carryOverToFutureTasks(task.getPlanId(), task.getTaskDate(), task.getTotalRequired());

        CheckInRecord record = new CheckInRecord();
        record.setId(dataStore.generateCheckInId());
        record.setTaskId(taskId);
        record.setPlanId(task.getPlanId());
        record.setTaskDate(task.getTaskDate());
        record.setCompletedLessons(0);
        record.setStatus(TaskStatus.SKIPPED);
        record.setRemark("跳过任务，任务顺延");

        dataStore.saveCheckInRecord(record);

        return record;
    }
}
