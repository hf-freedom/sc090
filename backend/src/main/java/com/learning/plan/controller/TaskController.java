package com.learning.plan.controller;

import com.learning.plan.model.DailyTask;
import com.learning.plan.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @GetMapping("/today/{planId}")
    public ApiResponse<DailyTask> getTodayTask(@PathVariable Long planId) {
        try {
            DailyTask task = taskService.getTodayTask(planId);
            return ApiResponse.success(task);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/plan/{planId}")
    public ApiResponse<List<DailyTask>> getTasksByPlanId(@PathVariable Long planId) {
        try {
            List<DailyTask> tasks = taskService.getTasksByPlanId(planId);
            return ApiResponse.success(tasks);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{taskId}")
    public ApiResponse<DailyTask> getTaskById(@PathVariable Long taskId) {
        try {
            DailyTask task = taskService.getTaskById(taskId);
            if (task == null) {
                return ApiResponse.error("任务不存在");
            }
            return ApiResponse.success(task);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
