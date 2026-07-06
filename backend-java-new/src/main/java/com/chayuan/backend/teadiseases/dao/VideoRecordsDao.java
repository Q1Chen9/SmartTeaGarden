package com.chayuan.backend.teadiseases.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chayuan.backend.teadiseases.entity.VideoRecords;

import java.util.List;

/**
 * 视频记录数据访问层接口
 */
public interface VideoRecordsDao {
    
    /**
     * 分页查询视频记录
     * @param pageNum 页码
     * @param pageSize 页面大小
     * @param search 搜索关键词
     * @return 分页结果
     */
    Page<VideoRecords> selectPage(Integer pageNum, Integer pageSize, String search);
    
    /**
     * 查询所有视频记录
     * @return 记录列表
     */
    List<VideoRecords> selectAll();
    
    /**
     * 根据ID查询视频记录
     * @param id 记录ID
     * @return 记录信息
     */
    VideoRecords selectById(Integer id);
    
    /**
     * 根据用户名查询视频记录
     * @param username 用户名
     * @return 记录列表
     */
    List<VideoRecords> selectByUsername(String username);
    
    /**
     * 根据置信度范围查询视频记录
     * @param minConf 最小置信度
     * @param maxConf 最大置信度
     * @return 记录列表
     */
    List<VideoRecords> selectByConfRange(String minConf, String maxConf);
    
    /**
     * 根据时间范围查询视频记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 记录列表
     */
    List<VideoRecords> selectByTimeRange(String startTime, String endTime);
    
    /**
     * 根据权重查询视频记录
     * @param weight 权重
     * @return 记录列表
     */
    List<VideoRecords> selectByWeight(String weight);
    
    /**
     * 插入视频记录
     * @param record 记录信息
     * @return 影响行数
     */
    int insert(VideoRecords record);
    
    /**
     * 更新视频记录
     * @param record 记录信息
     * @return 影响行数
     */
    int update(VideoRecords record);
    
    /**
     * 根据ID删除视频记录
     * @param id 记录ID
     * @return 影响行数
     */
    int deleteById(Integer id);
    
    /**
     * 批量删除视频记录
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
     * 根据输入视频路径查询记录
     * @param inputVideo 输入视频路径
     * @return 记录信息
     */
    VideoRecords selectByInputVideo(String inputVideo);
    
    /**
     * 根据输出视频路径查询记录
     * @param outVideo 输出视频路径
     * @return 记录信息
     */
    VideoRecords selectByOutVideo(String outVideo);
}