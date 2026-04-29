package com.learning.plan.controller;

import com.learning.plan.model.LearningStatistics;
import com.learning.plan.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "*")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/{planId}")
    public ApiResponse<LearningStatistics> getStatistics(@PathVariable Long planId) {
        try {
            LearningStatistics stats = statisticsService.getStatistics(planId);
            return ApiResponse.success(stats);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
