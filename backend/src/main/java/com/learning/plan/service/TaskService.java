package com.learning.plan.service;

import com.learning.plan.model.*;
import com.learning.plan.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    @Autowired
    private DataStore dataStore;

    public void carryOverToFutureTasks(Long planId, LocalDate fromDate, int lessons) {
        List<DailyTask> futureTasks = dataStore.getTasksByPlanId(planId).stream()
                .filter(t -> t.getTaskDate().isAfter(fromDate))
                .filter(t -> t.getStatus() == TaskStatus.PENDING)
                .sorted(Comparator.comparing(DailyTask::getTaskDate))
                .collect(Collectors.toList());

        if (futureTasks.isEmpty()) {
            DailyTask lastTask = dataStore.getTasksByPlanId(planId).stream()
                    .max(Comparator.comparing(DailyTask::getTaskDate))
                    .orElse(null);
            
            if (lastTask != null) {
                LocalDate newDate = lastTask.getTaskDate().plusDays(1);
                DailyTask newTask = new DailyTask();
                newTask.setId(dataStore.generateTaskId());
                newTask.setPlanId(planId);
                newTask.setTaskDate(newDate);
                newTask.setPlannedLessons(0);
                newTask.setCarriedOverLessons(lessons);
                dataStore.saveTask(newTask);
                
                LearningPlan plan = dataStore.getPlan(planId);
                if (plan != null && newDate.isAfter(plan.getEstimatedEndDate())) {
                    plan.setEstimatedEndDate(newDate);
                    dataStore.savePlan(plan);
                }
            }
            return;
        }

        int remainingLessons = lessons;
        for (DailyTask task : futureTasks) {
            if (remainingLessons <= 0) break;
            task.setCarriedOverLessons(task.getCarriedOverLessons() + remainingLessons);
            dataStore.saveTask(task);
            remainingLessons = 0;
        }
    }

    public DailyTask getTodayTask(Long planId) {
        LocalDate today = LocalDate.now();
        return dataStore.getTasksByPlanId(planId).stream()
                .filter(t -> t.getTaskDate().equals(today))
                .findFirst()
                .orElse(null);
    }

    public List<DailyTask> getTasksByPlanId(Long planId) {
        return dataStore.getTasksByPlanId(planId);
    }

    public DailyTask getTaskById(Long taskId) {
        return dataStore.getTask(taskId);
    }

    public void checkAndRescheduleIfNeeded(Long planId) {
        LearningPlan plan = dataStore.getPlan(planId);
        if (plan == null) return;

        LocalDate today = LocalDate.now();
        List<DailyTask> pastTasks = dataStore.getTasksByPlanId(planId).stream()
                .filter(t -> t.getTaskDate().isBefore(today))
                .sorted(Comparator.comparing(DailyTask::getTaskDate).reversed())
                .collect(Collectors.toList());

        int consecutiveFailedDays = 0;
        LocalDate checkDate = today.minusDays(1);

        for (DailyTask task : pastTasks) {
            if (task.getTaskDate().isAfter(checkDate)) continue;
            
            if (task.getTaskDate().isEqual(checkDate)) {
                if (task.getStatus() == TaskStatus.DELAYED || 
                    task.getStatus() == TaskStatus.SKIPPED) {
                    consecutiveFailedDays++;
                    checkDate = checkDate.minusDays(1);
                } else if (task.getStatus() == TaskStatus.LEAVE) {
                    checkDate = checkDate.minusDays(1);
                } else {
                    break;
                }
            } else {
                break;
            }
        }

        if (consecutiveFailedDays >= 3) {
            int currentDaily = plan.getCurrentDailyLessons();
            int newDaily = Math.min(currentDaily + 1, plan.getDailyLessons() * 2);
            plan.setCurrentDailyLessons(newDaily);
            dataStore.savePlan(plan);
            rescheduleFutureTasks(planId, newDaily);
        }
    }

    private void rescheduleFutureTasks(Long planId, int newDailyLessons) {
        LocalDate today = LocalDate.now();
        List<DailyTask> futureTasks = dataStore.getTasksByPlanId(planId).stream()
                .filter(t -> t.getTaskDate().isAfter(today))
                .sorted(Comparator.comparing(DailyTask::getTaskDate))
                .collect(Collectors.toList());

        int totalCarriedOver = futureTasks.stream()
                .mapToInt(t -> t.getCarriedOverLessons() + t.getPlannedLessons())
                .sum();

        for (DailyTask task : futureTasks) {
            if (totalCarriedOver <= 0) break;
            int daily = Math.min(newDailyLessons, totalCarriedOver);
            task.setPlannedLessons(daily);
            task.setCarriedOverLessons(0);
            dataStore.saveTask(task);
            totalCarriedOver -= daily;
        }

        if (totalCarriedOver > 0) {
            DailyTask lastTask = futureTasks.stream()
                    .max(Comparator.comparing(DailyTask::getTaskDate))
                    .orElse(null);
            
            if (lastTask != null) {
                LocalDate newDate = lastTask.getTaskDate().plusDays(1);
                while (totalCarriedOver > 0) {
                    int daily = Math.min(newDailyLessons, totalCarriedOver);
                    DailyTask newTask = new DailyTask();
                    newTask.setId(dataStore.generateTaskId());
                    newTask.setPlanId(planId);
                    newTask.setTaskDate(newDate);
                    newTask.setPlannedLessons(daily);
                    newTask.setCarriedOverLessons(0);
                    dataStore.saveTask(newTask);
                    
                    totalCarriedOver -= daily;
                    newDate = newDate.plusDays(1);
                }
            }
        }

        LearningPlan plan = dataStore.getPlan(planId);
        if (plan != null) {
            LocalDate latestTaskDate = dataStore.getTasksByPlanId(planId).stream()
                    .max(Comparator.comparing(DailyTask::getTaskDate))
                    .map(DailyTask::getTaskDate)
                    .orElse(plan.getEstimatedEndDate());
            plan.setEstimatedEndDate(latestTaskDate);
            dataStore.savePlan(plan);
        }
    }
}
