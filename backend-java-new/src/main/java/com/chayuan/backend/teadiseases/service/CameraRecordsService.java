package com.chayuan.backend.teadiseases.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chayuan.backend.teadiseases.entity.CameraRecords;

import java.util.List;

/**
 * 摄像头记录服务接口
 */
public interface CameraRecordsService {
    
    /**
     * 分页查询摄像头记录
     * @param pageNum 页码
     * @param pageSize 页面大小
     * @param search 搜索关键词
     * @return 分页结果
     */
    Page<CameraRecords> findPage(Integer pageNum, Integer pageSize, String search);
    
    /**
     * 获取所有摄像头记录
     * @return 记录列表
     */
    List<CameraRecords> getAllRecords();
    
    /**
     * 根据ID查询摄像头记录
     * @param id 记录ID
     * @return 记录信息
     */
    CameraRecords getRecordById(Integer id);
    
    /**
     * 根据用户名查询摄像头记录
     * @param username 用户名
     * @return 记录列表
     */
    List<CameraRecords> getRecordsByUsername(String username);
    
    /**
     * 根据置信度范围查询摄像头记录
     * @param minConf 最小置信度
     * @param maxConf 最大置信度
     * @return 记录列表
     */
    List<CameraRecords> getRecordsByConfRange(String minConf, String maxConf);
    
    /**
     * 保存摄像头记录
     * @param record 记录信息
     * @return 保存结果
     */
    boolean saveRecord(CameraRecords record);
    
    /**
     * 更新摄像头记录
     * @param record 记录信息
     * @return 更新结果
     */
    boolean updateRecord(CameraRecords record);
    
    /**
     * 删除摄像头记录
     * @param id 记录ID
     * @return 删除结果
     */
    boolean deleteRecord(Integer id);
    
    /**
     * 批量删除摄像头记录
     * @param ids 记录ID列表
     * @return 删除结果
     */
    boolean deleteRecords(List<Integer> ids);
    
    /**
     * 根据时间范围查询摄像头记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 记录列表
     */
    List<CameraRecords> getRecordsByTimeRange(String startTime, String endTime);
    
    /**
     * 根据权重查询摄像头记录
     * @param weight 权重
     * @return 记录列表
     */
    List<CameraRecords> getRecordsByWeight(String weight);
}