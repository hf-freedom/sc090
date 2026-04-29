package com.learning.plan.store;

import com.learning.plan.model.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class DataStore {

    private final AtomicLong planIdGenerator = new AtomicLong(1);
    private final AtomicLong taskIdGenerator = new AtomicLong(1);
    private final AtomicLong checkInIdGenerator = new AtomicLong(1);
    private final AtomicLong delayIdGenerator = new AtomicLong(1);

    private final Map<Long, LearningPlan> plans = new ConcurrentHashMap<>();
    private final Map<Long, DailyTask> tasks = new ConcurrentHashMap<>();
    private final Map<Long, CheckInRecord> checkInRecords = new ConcurrentHashMap<>();
    private final Map<Long, DelayRecord> delayRecords = new ConcurrentHashMap<>();

    public long generatePlanId() {
        return planIdGenerator.getAndIncrement();
    }

    public long generateTaskId() {
        return taskIdGenerator.getAndIncrement();
    }

    public long generateCheckInId() {
        return checkInIdGenerator.getAndIncrement();
    }

    public long generateDelayId() {
        return delayIdGenerator.getAndIncrement();
    }

    public void savePlan(LearningPlan plan) {
        plans.put(plan.getId(), plan);
    }

    public LearningPlan getPlan(Long id) {
        return plans.get(id);
    }

    public List<LearningPlan> getAllPlans() {
        return new ArrayList<>(plans.values());
    }

    public void saveTask(DailyTask task) {
        tasks.put(task.getId(), task);
    }

    public DailyTask getTask(Long id) {
        return tasks.get(id);
    }

    public List<DailyTask> getAllTasks() {
        return new ArrayList<>(tasks.values());
    }

    public List<DailyTask> getTasksByPlanId(Long planId) {
        List<DailyTask> result = new ArrayList<>();
        for (DailyTask task : tasks.values()) {
            if (task.getPlanId().equals(planId)) {
                result.add(task);
            }
        }
        return result;
    }

    public void saveCheckInRecord(CheckInRecord record) {
        checkInRecords.put(record.getId(), record);
    }

    public List<CheckInRecord> getAllCheckInRecords() {
        return new ArrayList<>(checkInRecords.values());
    }

    public List<CheckInRecord> getCheckInRecordsByPlanId(Long planId) {
        List<CheckInRecord> result = new ArrayList<>();
        for (CheckInRecord record : checkInRecords.values()) {
            if (record.getPlanId().equals(planId)) {
                result.add(record);
            }
        }
        return result;
    }

    public void saveDelayRecord(DelayRecord record) {
        delayRecords.put(record.getId(), record);
    }

    public List<DelayRecord> getAllDelayRecords() {
        return new ArrayList<>(delayRecords.values());
    }

    public List<DelayRecord> getDelayRecordsByPlanId(Long planId) {
        List<DelayRecord> result = new ArrayList<>();
        for (DelayRecord record : delayRecords.values()) {
            if (record.getPlanId().equals(planId)) {
                result.add(record);
            }
        }
        return result;
    }
}
