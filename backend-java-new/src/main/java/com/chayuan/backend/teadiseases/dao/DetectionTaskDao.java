package com.chayuan.backend.teadiseases.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chayuan.backend.teadiseases.entity.DetectionTask;

import java.util.Date;
import java.util.List;

/**
 * 检测任务数据访问层接口
 */
public interface DetectionTaskDao {
    
    /**
     * 分页查询检测任务
     * @param pageNum 页码
     * @param pageSize 页面大小
     * @param search 搜索关键词
     * @return 分页结果
     */
    Page<DetectionTask> selectPage(Integer pageNum, Integer pageSize, String search);
    
    /**
     * 查询所有检测任务
     * @return 任务列表
     */
    List<DetectionTask> selectAll();
    
    /**
     * 根据ID查询检测任务
     * @param id 任务ID
     * @return 任务信息
     */
    DetectionTask selectById(Integer id);
    
    /**
     * 根据分配用户查询任务
     * @param assignedUser 分配用户
     * @return 任务列表
     */
    List<DetectionTask> selectByAssignedUser(String assignedUser);
    
    /**
     * 根据区域查询任务
     * @param area 区域
     * @return 任务列表
     */
    List<DetectionTask> selectByArea(String area);
    
    /**
     * 根据类型查询任务
     * @param type 任务类型
     * @return 任务列表
     */
    List<DetectionTask> selectByType(String type);
    
    /**
     * 查询未读任务
     * @return 未读任务列表
     */
    List<DetectionTask> selectUnreadTasks();
    
    /**
     * 根据创建时间范围查询任务
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @return 任务列表
     */
    List<DetectionTask> selectByCreatedAtRange(Date startDate, Date endDate);
    
    /**
     * 插入检测任务
     * @param task 任务信息
     * @return 影响行数
     */
    int insert(DetectionTask task);
    
    /**
     * 更新检测任务
     * @param task 任务信息
     * @return 影响行数
     */
    int update(DetectionTask task);
    
    /**
     * 根据ID删除检测任务
     * @param id 任务ID
     * @return 影响行数
     */
    int deleteById(Integer id);
    
    /**
     * 标记任务为已读
     * @param id 任务ID
     * @return 影响行数
     */
    int markAsRead(Integer id);
    
    /**
     * 批量删除任务
     * @param ids 任务ID列表
     * @return 影响行数
     */
    int deleteByIds(List<Integer> ids);
    
    /**
     * 统计未读任务数量
     * @return 未读任务数量
     */
    int countUnreadTasks();
    
    /**
     * 根据用户统计任务数量
     * @param assignedUser 分配用户
     * @return 任务数量
     */
    int countByAssignedUser(String assignedUser);
}