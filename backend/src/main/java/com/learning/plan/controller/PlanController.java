package com.learning.plan.controller;

import com.learning.plan.model.LearningPlan;
import com.learning.plan.service.LearningPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
@CrossOrigin(origins = "*")
public class PlanController {

    @Autowired
    private LearningPlanService learningPlanService;

    @PostMapping
    public ApiResponse<LearningPlan> createPlan(@RequestBody CreatePlanRequest request) {
        try {
            LearningPlan plan = learningPlanService.createPlan(
                request.getName(),
                request.getTotalLessons(),
                request.getDailyLessons()
            );
            return ApiResponse.success("学习计划创建成功", plan);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{planId}")
    public ApiResponse<LearningPlan> getPlan(@PathVariable Long planId) {
        try {
            LearningPlan plan = learningPlanService.getPlan(planId);
            if (plan == null) {
                return ApiResponse.error("学习计划不存在");
            }
            return ApiResponse.success(plan);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping
    public ApiResponse<List<LearningPlan>> getAllPlans() {
        try {
            List<LearningPlan> plans = learningPlanService.getAllPlans();
            return ApiResponse.success(plans);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    public static class CreatePlanRequest {
        private String name;
        private int totalLessons;
        private int dailyLessons;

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
    }
}
