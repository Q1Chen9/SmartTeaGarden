package com.chayuan.backend.teadiseases.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chayuan.backend.teadiseases.entity.CameraRecords;

import java.util.List;

/**
 * 摄像头记录数据访问层接口
 */
public interface CameraRecordsDao {
    
    /**
     * 分页查询摄像头记录
     * @param pageNum 页码
     * @param pageSize 页面大小
     * @param search 搜索关键词
     * @return 分页结果
     */
    Page<CameraRecords> selectPage(Integer pageNum, Integer pageSize, String search);
    
    /**
     * 查询所有摄像头记录
     * @return 记录列表
     */
    List<CameraRecords> selectAll();
    
    /**
     * 根据ID查询摄像头记录
     * @param id 记录ID
     * @return 记录信息
     */
    CameraRecords selectById(Integer id);
    
    /**
     * 根据用户名查询摄像头记录
     * @param username 用户名
     * @return 记录列表
     */
    List<CameraRecords> selectByUsername(String username);
    
    /**
     * 根据置信度范围查询摄像头记录
     * @param minConf 最小置信度
     * @param maxConf 最大置信度
     * @return 记录列表
     */
    List<CameraRecords> selectByConfRange(String minConf, String maxConf);
    
    /**
     * 根据时间范围查询摄像头记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 记录列表
     */
    List<CameraRecords> selectByTimeRange(String startTime, String endTime);
    
    /**
     * 根据权重查询摄像头记录
     * @param weight 权重
     * @return 记录列表
     */
    List<CameraRecords> selectByWeight(String weight);
    
    /**
     * 插入摄像头记录
     * @param record 记录信息
     * @return 影响行数
     */
    int insert(CameraRecords record);
    
    /**
     * 更新摄像头记录
     * @param record 记录信息
     * @return 影响行数
     */
    int update(CameraRecords record);
    
    /**
     * 根据ID删除摄像头记录
     * @param id 记录ID
     * @return 影响行数
     */
    int deleteById(Integer id);
    
    /**
     * 批量删除摄像头记录
     * @param ids 记录ID列表
     * @return 影响行数
     */
    int deleteByIds(List<Integer> ids);
    
    /**
     * 根据用户名统计记录数量
     * @param username 用户名
     * @return 记录数量
     */
    int countByUsername(String username);
    
    /**
     * 根据权重统计记录数量
     * @param weight 权重
     * @return 记录数量
     */
    int countByWeight(String weight);
    
    /**
     * 根据输出视频路径查询记录
     * @param outVideo 输出视频路径
     * @return 记录信息
     */
    CameraRecords selectByOutVideo(String outVideo);
    
    /**
     * 获取最近的摄像头记录
     * @param limit 限制数量
     * @return 记录列表
     */
    List<CameraRecords> selectRecentRecords(Integer limit);
}