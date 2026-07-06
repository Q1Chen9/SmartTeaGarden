package com.chayuan.backend.teadiseases.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chayuan.backend.teadiseases.entity.ImgRecords;

import java.util.List;

/**
 * 图片记录数据访问层接口
 */
public interface ImgRecordsDao {
    
    /**
     * 分页查询图片记录
     * @param pageNum 页码
     * @param pageSize 页面大小
     * @param search 搜索关键词
     * @return 分页结果
     */
    Page<ImgRecords> selectPage(Integer pageNum, Integer pageSize, String search);
    
    /**
     * 查询所有图片记录
     * @return 记录列表
     */
    List<ImgRecords> selectAll();
    
    /**
     * 根据ID查询图片记录
     * @param id 记录ID
     * @return 记录信息
     */
    ImgRecords selectById(Integer id);
    
    /**
     * 根据用户名查询图片记录
     * @param username 用户名
     * @return 记录列表
     */
    List<ImgRecords> selectByUsername(String username);
    
    /**
     * 根据标签查询图片记录
     * @param label 标签
     * @return 记录列表
     */
    List<ImgRecords> selectByLabel(String label);
    
    /**
     * 根据AI模型查询图片记录
     * @param ai AI模型
     * @return 记录列表
     */
    List<ImgRecords> selectByAi(String ai);
    
    /**
     * 根据置信度范围查询图片记录
     * @param minConfidence 最小置信度
     * @param maxConfidence 最大置信度
     * @return 记录列表
     */
    List<ImgRecords> selectByConfidenceRange(String minConfidence, String maxConfidence);
    
    /**
     * 根据时间范围查询图片记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 记录列表
     */
    List<ImgRecords> selectByTimeRange(String startTime, String endTime);
    
    /**
     * 根据权重查询图片记录
     * @param weight 权重
     * @return 记录列表
     */
    List<ImgRecords> selectByWeight(String weight);
    
    /**
     * 插入图片记录
     * @param record 记录信息
     * @return 影响行数
     */
    int insert(ImgRecords record);
    
    /**
     * 更新图片记录
     * @param record 记录信息
     * @return 影响行数
     */
    int update(ImgRecords record);
    
    /**
     * 根据ID删除图片记录
     * @param id 记录ID
     * @return 影响行数
     */
    int deleteById(Integer id);
    
    /**
     * 批量删除图片记录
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
     * 根据标签统计记录数量
     * @param label 标签
     * @return 记录数量
     */
    int countByLabel(String label);
    
    /**
     * 根据建议查询图片记录
     * @param suggestion 建议
     * @return 记录列表
     */
    List<ImgRecords> selectBySuggestion(String suggestion);
}