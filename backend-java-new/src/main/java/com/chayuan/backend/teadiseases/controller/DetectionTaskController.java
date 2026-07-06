package com.chayuan.backend.teadiseases.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.chayuan.backend.teadiseases.common.Result;
import com.chayuan.backend.teadiseases.entity.DetectionTask;
import com.chayuan.backend.teadiseases.mapper.DetectionTaskMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/detection-tasks")
public class DetectionTaskController {

    @Resource
    private DetectionTaskMapper detectionTaskMapper;

    @GetMapping
    public Result<List<DetectionTask>> getDetectionTasks(@RequestParam String username) {
        QueryWrapper<DetectionTask> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("assignedUser", username);
        List<DetectionTask> tasks = detectionTaskMapper.selectList(queryWrapper);
        return Result.success(tasks);
    }

    @PutMapping("/{id}/read")
    public Result<?> markAsRead(@PathVariable Integer id) {
        DetectionTask task = detectionTaskMapper.selectById(id);
        if (task != null) {
            task.setRead(true);
            detectionTaskMapper.updateById(task);
            return Result.success();
        }
        return Result.error("-1", "Task not found");
    }
} 