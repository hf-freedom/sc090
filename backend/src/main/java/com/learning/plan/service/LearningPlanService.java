package com.learning.plan.service;

import com.learning.plan.model.*;
import com.learning.plan.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class LearningPlanService {

    @Autowired
    private DataStore dataStore;

    public LearningPlan createPlan(String name, int totalLessons, int dailyLessons) {
        LearningPlan plan = new LearningPlan();
        plan.setId(dataStore.generatePlanId());
        plan.setName(name);
        plan.setTotalLessons(totalLessons);
        plan.setDailyLessons(dailyLessons);
        plan.setCurrentDailyLessons(dailyLessons);
        plan.setStartDate(LocalDate.now());
        
        int totalDays = (int) Math.ceil((double) totalLessons / dailyLessons);
        plan.setEstimatedEndDate(LocalDate.now().plusDays(totalDays - 1));
        
        dataStore.savePlan(plan);
        
        generateInitialTasks(plan);
        
        return plan;
    }

    private void generateInitialTasks(LearningPlan plan) {
        LocalDate currentDate = plan.getStartDate();
        int remainingLessons = plan.getTotalLessons();
        
        while (remainingLessons > 0) {
            int dailyLessons = Math.min(plan.getCurrentDailyLessons(), remainingLessons);
            
            DailyTask task = new DailyTask();
            task.setId(dataStore.generateTaskId());
            task.setPlanId(plan.getId());
            task.setTaskDate(currentDate);
            task.setPlannedLessons(dailyLessons);
            task.setCarriedOverLessons(0);
            task.setToday(currentDate.equals(LocalDate.now()));
            
            dataStore.saveTask(task);
            
            remainingLessons -= dailyLessons;
            currentDate = currentDate.plusDays(1);
        }
    }

    public LearningPlan getPlan(Long planId) {
        return dataStore.getPlan(planId);
    }

    public List<LearningPlan> getAllPlans() {
        return dataStore.getAllPlans();
    }
}
