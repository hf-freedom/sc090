package com.learning.plan.scheduler;

import com.learning.plan.model.*;
import com.learning.plan.service.TaskService;
import com.learning.plan.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DailyScheduler {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private TaskService taskService;

    @Scheduled(cron = "0 0 0 * * ?")
    public void executeDailyTasks() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        List<LearningPlan> plans = dataStore.getAllPlans();

        for (LearningPlan plan : plans) {
            if (!plan.isActive()) continue;

            checkYesterdayTask(plan, yesterday);

            generateTodayTaskIfNeeded(plan, today);

            taskService.checkAndRescheduleIfNeeded(plan.getId());
        }
    }

    private void checkYesterdayTask(LearningPlan plan, LocalDate yesterday) {
        List<DailyTask> tasks = dataStore.getTasksByPlanId(plan.getId());
        
        DailyTask yesterdayTask = tasks.stream()
                .filter(t -> t.getTaskDate().equals(yesterday))
                .findFirst()
                .orElse(null);

        if (yesterdayTask == null) return;

        if (yesterdayTask.getStatus() == TaskStatus.PENDING) {
            yesterdayTask.setStatus(TaskStatus.DELAYED);
            yesterdayTask.setUpdatedAt(LocalDate.now());
            dataStore.saveTask(yesterdayTask);

            int delayedLessons = yesterdayTask.getTotalRequired();
            taskService.carryOverToFutureTasks(plan.getId(), yesterday, delayedLessons);

            DelayRecord delayRecord = new DelayRecord();
            delayRecord.setId(dataStore.generateDelayId());
            delayRecord.setPlanId(plan.getId());
            delayRecord.setTaskId(yesterdayTask.getId());
            delayRecord.setTaskDate(yesterday);
            delayRecord.setDelayedLessons(delayedLessons);
            delayRecord.setReason("未完成昨日任务");
            dataStore.saveDelayRecord(delayRecord);
        }
    }

    private void generateTodayTaskIfNeeded(LearningPlan plan, LocalDate today) {
        List<DailyTask> tasks = dataStore.getTasksByPlanId(plan.getId());
        
        boolean hasTodayTask = tasks.stream()
                .anyMatch(t -> t.getTaskDate().equals(today));

        if (!hasTodayTask) {
            DailyTask lastTask = tasks.stream()
                    .max((t1, t2) -> t1.getTaskDate().compareTo(t2.getTaskDate()))
                    .orElse(null);

            if (lastTask != null && lastTask.getStatus() == TaskStatus.PENDING) {
                DailyTask newTask = new DailyTask();
                newTask.setId(dataStore.generateTaskId());
                newTask.setPlanId(plan.getId());
                newTask.setTaskDate(today);
                newTask.setPlannedLessons(0);
                newTask.setCarriedOverLessons(lastTask.getTotalRequired());
                newTask.setToday(true);
                dataStore.saveTask(newTask);
            }
        }
    }
}
