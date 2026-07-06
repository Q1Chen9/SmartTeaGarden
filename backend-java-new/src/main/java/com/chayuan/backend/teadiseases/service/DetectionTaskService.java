package com.chayuan.backend.teadiseases.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chayuan.backend.teadiseases.entity.DetectionTask;

import java.util.List;

/**
 * 检测任务服务接口
 */
public interface DetectionTaskService {
    
    /**
     * 分页查询检测任务
     * @param pageNum 页码
     * @param pageSize 页面大小
     * @param search 搜索关键词
     * @return 分页结果
     */
    Page<DetectionTask> findPage(Integer pageNum, Integer pageSize, String search);
    
    /**
     * 获取所有检测任务
     * @return 任务列表
     */
    List<DetectionTask> getAllTasks();
    
    /**
     * 根据ID查询检测任务
     * @param id 任务ID
     * @return 任务信息
     */
    DetectionTask getTaskById(Integer id);
    
    /**
     * 根据分配用户查询任务
     * @param assignedUser 分配用户
     * @return 任务列表
     */
    List<DetectionTask> getTasksByAssignedUser(String assignedUser);
    
    /**
     * 根据区域查询任务
     * @param area 区域
     * @return 任务列表
     */
    List<DetectionTask> getTasksByArea(String area);
    
    /**
     * 根据类型查询任务
     * @param type 任务类型
     * @return 任务列表
     */
    List<DetectionTask> getTasksByType(String type);
    
    /**
     * 获取未读任务
     * @return 未读任务列表
     */
    List<DetectionTask> getUnreadTasks();
    
    /**
     * 保存检测任务
     * @param task 任务信息
     * @return 保存结果
     */
    boolean saveTask(DetectionTask task);
    
    /**
     * 更新检测任务
     * @param task 任务信息
     * @return 更新结果
     */
    boolean updateTask(DetectionTask task);
    
    /**
     * 删除检测任务
     * @param id 任务ID
     * @return 删除结果
     */
    boolean deleteTask(Integer id);
    
    /**
     * 标记任务为已读
     * @param id 任务ID
     * @return 更新结果
     */
    boolean markAsRead(Integer id);
}