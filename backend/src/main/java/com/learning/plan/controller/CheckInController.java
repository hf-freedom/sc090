package com.learning.plan.controller;

import com.learning.plan.model.CheckInRecord;
import com.learning.plan.service.CheckInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkin")
@CrossOrigin(origins = "*")
public class CheckInController {

    @Autowired
    private CheckInService checkInService;

    @PostMapping
    public ApiResponse<CheckInRecord> checkIn(@RequestBody CheckInRequest request) {
        try {
            CheckInRecord record = checkInService.checkIn(
                request.getTaskId(),
                request.getCompletedLessons()
            );
            return ApiResponse.success("打卡成功", record);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/leave")
    public ApiResponse<CheckInRecord> applyLeave(@RequestBody LeaveRequest request) {
        try {
            CheckInRecord record = checkInService.applyLeave(request.getTaskId());
            return ApiResponse.success("请假成功", record);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/skip")
    public ApiResponse<CheckInRecord> skipTask(@RequestBody SkipRequest request) {
        try {
            CheckInRecord record = checkInService.skipTask(request.getTaskId());
            return ApiResponse.success("跳过成功", record);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    public static class CheckInRequest {
        private Long taskId;
        private int completedLessons;

        public Long getTaskId() {
            return taskId;
        }

        public void setTaskId(Long taskId) {
            this.taskId = taskId;
        }

        public int getCompletedLessons() {
            return completedLessons;
        }

        public void setCompletedLessons(int completedLessons) {
            this.completedLessons = completedLessons;
        }
    }

    public static class LeaveRequest {
        private Long taskId;

        public Long getTaskId() {
            return taskId;
        }

        public void setTaskId(Long taskId) {
            this.taskId = taskId;
        }
    }

    public static class SkipRequest {
        private Long taskId;

        public Long getTaskId() {
            return taskId;
        }

        public void setTaskId(Long taskId) {
            this.taskId = taskId;
        }
    }
}
