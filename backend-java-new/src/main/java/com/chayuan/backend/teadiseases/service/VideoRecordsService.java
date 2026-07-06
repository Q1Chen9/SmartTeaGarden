package com.chayuan.backend.teadiseases.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chayuan.backend.teadiseases.entity.VideoRecords;

import java.util.List;

/**
 * 视频记录服务接口
 */
public interface VideoRecordsService {
    
    /**
     * 分页查询视频记录
     * @param pageNum 页码
     * @param pageSize 页面大小
     * @param search 搜索关键词
     * @return 分页结果
     */
    Page<VideoRecords> findPage(Integer pageNum, Integer pageSize, String search);
    
    /**
     * 获取所有视频记录
     * @return 记录列表
     */
    List<VideoRecords> getAllRecords();
    
    /**
     * 根据ID查询视频记录
     * @param id 记录ID
     * @return 记录信息
     */
    VideoRecords getRecordById(Integer id);
    
    /**
     * 根据用户名查询视频记录
     * @param username 用户名
     * @return 记录列表
     */
    List<VideoRecords> getRecordsByUsername(String username);
    
    /**
     * 根据置信度范围查询视频记录
     * @param minConf 最小置信度
     * @param maxConf 最大置信度
     * @return 记录列表
     */
    List<VideoRecords> getRecordsByConfRange(String minConf, String maxConf);
    
    /**
     * 保存视频记录
     * @param record 记录信息
     * @return 保存结果
     */
    boolean saveRecord(VideoRecords record);
    
    /**
     * 更新视频记录
     * @param record 记录信息
     * @return 更新结果
     */
    boolean updateRecord(VideoRecords record);
    
    /**
     * 删除视频记录
     * @param id 记录ID
     * @return 删除结果
     */
    boolean deleteRecord(Integer id);
    
    /**
     * 批量删除视频记录
     * @param ids 记录ID列表
     * @return 删除结果
     */
    boolean deleteRecords(List<Integer> ids);
    
    /**
     * 根据时间范围查询视频记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 记录列表
     */
    List<VideoRecords> getRecordsByTimeRange(String startTime, String endTime);
    
    /**
     * 根据权重查询视频记录
     * @param weight 权重
     * @return 记录列表
     */
    List<VideoRecords> getRecordsByWeight(String weight);
}