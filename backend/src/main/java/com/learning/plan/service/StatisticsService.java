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
public class StatisticsService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private TaskService taskService;

    public LearningStatistics getStatistics(Long planId) {
        LearningPlan plan = dataStore.getPlan(planId);
        if (plan == null) {
            throw new RuntimeException("学习计划不存在");
        }

        List<DailyTask> tasks = dataStore.getTasksByPlanId(planId);
        List<CheckInRecord> checkInRecords = dataStore.getCheckInRecordsByPlanId(planId);
        List<DelayRecord> delayRecords = dataStore.getDelayRecordsByPlanId(planId);

        LearningStatistics stats = new LearningStatistics();
        stats.setPlanId(planId);

        int totalPlanned = tasks.stream()
                .mapToInt(t -> t.getPlannedLessons() + t.getCarriedOverLessons())
                .sum();
        int totalCompleted = tasks.stream()
                .mapToInt(DailyTask::getCompletedLessons)
                .sum();

        double totalCompletionRate = totalPlanned > 0 ? (double) totalCompleted / totalPlanned * 100 : 0;
        stats.setTotalCompletionRate(Math.round(totalCompletionRate * 100.0) / 100.0);
        stats.setCompletedLessons(totalCompleted);

        int remaining = tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.PENDING)
                .mapToInt(t -> t.getPlannedLessons() + t.getCarriedOverLessons())
                .sum();
        stats.setRemainingLessons(remaining);

        DailyTask todayTask = taskService.getTodayTask(planId);
        if (todayTask != null) {
            int todayRequired = todayTask.getTotalRequired();
            double todayRate = todayRequired > 0 ? (double) todayTask.getCompletedLessons() / todayRequired * 100 : 0;
            stats.setTodayCompletionRate(Math.round(todayRate * 100.0) / 100.0);
        } else {
            stats.setTodayCompletionRate(100.0);
        }

        int currentStreak = calculateCurrentStreak(tasks);
        int longestStreak = calculateLongestStreak(tasks);
        stats.setCurrentStreak(currentStreak);
        stats.setLongestStreak(longestStreak);

        stats.setDelayedDays(delayRecords.size());

        ReminderStatus reminderStatus = calculateReminderStatus(plan, tasks, delayRecords);
        stats.setReminderStatus(reminderStatus);
        stats.setStatusDescription(reminderStatus.getDescription());

        return stats;
    }

    private int calculateCurrentStreak(List<DailyTask> tasks) {
        LocalDate today = LocalDate.now();
        List<DailyTask> sortedTasks = tasks.stream()
                .sorted(Comparator.comparing(DailyTask::getTaskDate).reversed())
                .collect(Collectors.toList());

        int streak = 0;
        LocalDate checkDate = today;

        for (DailyTask task : sortedTasks) {
            if (task.getTaskDate().isAfter(today)) continue;

            if (task.getTaskDate().isEqual(checkDate) || 
                task.getTaskDate().isEqual(checkDate.minusDays(1))) {
                
                if (task.getStatus() == TaskStatus.COMPLETED || 
                    task.getStatus() == TaskStatus.PARTIAL) {
                    streak++;
                    checkDate = task.getTaskDate();
                } else if (task.getStatus() == TaskStatus.LEAVE) {
                    checkDate = task.getTaskDate();
                } else {
                    break;
                }
            }
        }

        return streak;
    }

    private int calculateLongestStreak(List<DailyTask> tasks) {
        LocalDate today = LocalDate.now();
        List<DailyTask> sortedTasks = tasks.stream()
                .filter(t -> !t.getTaskDate().isAfter(today))
                .sorted(Comparator.comparing(DailyTask::getTaskDate))
                .collect(Collectors.toList());

        int maxStreak = 0;
        int currentStreak = 0;
        LocalDate lastDate = null;

        for (DailyTask task : sortedTasks) {
            if (task.getStatus() == TaskStatus.COMPLETED || 
                task.getStatus() == TaskStatus.PARTIAL) {
                
                if (lastDate == null || 
                    task.getTaskDate().isEqual(lastDate.plusDays(1))) {
                    currentStreak++;
                } else if (task.getTaskDate().isEqual(lastDate)) {
                    // 同一天的任务，不增加连续天数
                } else {
                    currentStreak = 1;
                }
                
                maxStreak = Math.max(maxStreak, currentStreak);
                lastDate = task.getTaskDate();
            } else if (task.getStatus() == TaskStatus.LEAVE) {
                lastDate = task.getTaskDate();
            } else {
                currentStreak = 0;
                lastDate = null;
            }
        }

        return maxStreak;
    }

    private ReminderStatus calculateReminderStatus(LearningPlan plan, 
                                                     List<DailyTask> tasks, 
                                                     List<DelayRecord> delayRecords) {
        LocalDate today = LocalDate.now();
        
        List<DailyTask> recentFailedTasks = tasks.stream()
                .filter(t -> t.getTaskDate().isBefore(today))
                .filter(t -> t.getStatus() == TaskStatus.DELAYED)
                .sorted(Comparator.comparing(DailyTask::getTaskDate).reversed())
                .collect(Collectors.toList());

        int consecutiveFailedDays = 0;
        LocalDate checkDate = today.minusDays(1);
        
        for (DailyTask task : recentFailedTasks) {
            if (task.getTaskDate().isEqual(checkDate)) {
                consecutiveFailedDays++;
                checkDate = checkDate.minusDays(1);
            } else {
                break;
            }
        }

        int carriedOverLessons = tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.PENDING)
                .mapToInt(DailyTask::getCarriedOverLessons)
                .sum();

        if (consecutiveFailedDays >= 5) {
            return ReminderStatus.NEED_ADJUSTMENT;
        } else if (consecutiveFailedDays >= 3) {
            return ReminderStatus.SEVERE_DELAY;
        } else if (consecutiveFailedDays >= 1 || carriedOverLessons > 0) {
            return ReminderStatus.MILD_DELAY;
        } else {
            return ReminderStatus.NORMAL;
        }
    }
}
