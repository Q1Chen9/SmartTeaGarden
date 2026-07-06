package com.chayuan.backend.teadiseases.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chayuan.backend.teadiseases.entity.LeafGradeRecords;

import java.util.List;

/**
 * 叶片等级记录服务接口
 */
public interface LeafGradeRecordsService {
    
    /**
     * 分页查询叶片等级记录
     * @param pageNum 页码
     * @param pageSize 页面大小
     * @param search 搜索关键词
     * @return 分页结果
     */
    Page<LeafGradeRecords> findPage(Integer pageNum, Integer pageSize, String search);
    
    /**
     * 获取所有叶片等级记录
     * @return 记录列表
     */
    List<LeafGradeRecords> getAllRecords();
    
    /**
     * 根据ID查询叶片等级记录
     * @param id 记录ID
     * @return 记录信息
     */
    LeafGradeRecords getRecordById(Integer id);
    
    /**
     * 根据用户名查询叶片等级记录
     * @param username 用户名
     * @return 记录列表
     */
    List<LeafGradeRecords> getRecordsByUsername(String username);
    
    /**
     * 根据标签查询叶片等级记录
     * @param label 标签
     * @return 记录列表
     */
    List<LeafGradeRecords> getRecordsByLabel(String label);
    
    /**
     * 根据AI模型查询叶片等级记录
     * @param ai AI模型
     * @return 记录列表
     */
    List<LeafGradeRecords> getRecordsByAi(String ai);
    
    /**
     * 根据置信度范围查询叶片等级记录
     * @param minConfidence 最小置信度
     * @param maxConfidence 最大置信度
     * @return 记录列表
     */
    List<LeafGradeRecords> getRecordsByConfidenceRange(String minConfidence, String maxConfidence);
    
    /**
     * 保存叶片等级记录
     * @param record 记录信息
     * @return 保存结果
     */
    boolean saveRecord(LeafGradeRecords record);
    
    /**
     * 更新叶片等级记录
     * @param record 记录信息
     * @return 更新结果
     */
    boolean updateRecord(LeafGradeRecords record);
    
    /**
     * 删除叶片等级记录
     * @param id 记录ID
     * @return 删除结果
     */
    boolean deleteRecord(Integer id);
    
    /**
     * 批量删除叶片等级记录
     * @param ids 记录ID列表
     * @return 删除结果
     */
    boolean deleteRecords(List<Integer> ids);
    
    /**
     * 根据时间范围查询叶片等级记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 记录列表
     */
    List<LeafGradeRecords> getRecordsByTimeRange(String startTime, String endTime);
    
    /**
     * 根据权重查询叶片等级记录
     * @param weight 权重
     * @return 记录列表
     */
    List<LeafGradeRecords> getRecordsByWeight(String weight);
    
    /**
     * 根据建议查询叶片等级记录
     * @param suggestion 建议
     * @return 记录列表
     */
    List<LeafGradeRecords> getRecordsBySuggestion(String suggestion);
}