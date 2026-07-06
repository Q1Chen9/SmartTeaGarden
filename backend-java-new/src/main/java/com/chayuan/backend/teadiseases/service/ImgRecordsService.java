package com.chayuan.backend.teadiseases.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chayuan.backend.teadiseases.entity.ImgRecords;

import java.util.List;

/**
 * 图片记录服务接口
 */
public interface ImgRecordsService {
    
    /**
     * 分页查询图片记录
     * @param pageNum 页码
     * @param pageSize 页面大小
     * @param search 搜索关键词
     * @return 分页结果
     */
    Page<ImgRecords> findPage(Integer pageNum, Integer pageSize, String search);
    
    /**
     * 获取所有图片记录
     * @return 记录列表
     */
    List<ImgRecords> getAllRecords();
    
    /**
     * 根据ID查询图片记录
     * @param id 记录ID
     * @return 记录信息
     */
    ImgRecords getRecordById(Integer id);
    
    /**
     * 根据用户名查询图片记录
     * @param username 用户名
     * @return 记录列表
     */
    List<ImgRecords> getRecordsByUsername(String username);
    
    /**
     * 根据标签查询图片记录
     * @param label 标签
     * @return 记录列表
     */
    List<ImgRecords> getRecordsByLabel(String label);
    
    /**
     * 根据AI模型查询图片记录
     * @param ai AI模型
     * @return 记录列表
     */
    List<ImgRecords> getRecordsByAi(String ai);
    
    /**
     * 根据置信度范围查询图片记录
     * @param minConfidence 最小置信度
     * @param maxConfidence 最大置信度
     * @return 记录列表
     */
    List<ImgRecords> getRecordsByConfidenceRange(String minConfidence, String maxConfidence);
    
    /**
     * 保存图片记录
     * @param record 记录信息
     * @return 保存结果
     */
    boolean saveRecord(ImgRecords record);
    
    /**
     * 更新图片记录
     * @param record 记录信息
     * @return 更新结果
     */
    boolean updateRecord(ImgRecords record);
    
    /**
     * 删除图片记录
     * @param id 记录ID
     * @return 删除结果
     */
    boolean deleteRecord(Integer id);
    
    /**
     * 批量删除图片记录
     * @param ids 记录ID列表
     * @return 删除结果
     */
    boolean deleteRecords(List<Integer> ids);
    
    /**
     * 根据时间范围查询图片记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 记录列表
     */
    List<ImgRecords> getRecordsByTimeRange(String startTime, String endTime);
}