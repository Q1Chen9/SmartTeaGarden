package com.chayuan.backend.teadiseases.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chayuan.backend.teadiseases.entity.LeafGradeRecords;

import java.util.List;

/**
 * 叶片等级记录数据访问层接口
 */
public interface LeafGradeRecordsDao {
    
    /**
     * 分页查询叶片等级记录
     * @param pageNum 页码
     * @param pageSize 页面大小
     * @param search 搜索关键词
     * @return 分页结果
     */
    Page<LeafGradeRecords> selectPage(Integer pageNum, Integer pageSize, String search);
    
    /**
     * 查询所有叶片等级记录
     * @return 记录列表
     */
    List<LeafGradeRecords> selectAll();
    
    /**
     * 根据ID查询叶片等级记录
     * @param id 记录ID
     * @return 记录信息
     */
    LeafGradeRecords selectById(Integer id);
    
    /**
     * 根据用户名查询叶片等级记录
     * @param username 用户名
     * @return 记录列表
     */
    List<LeafGradeRecords> selectByUsername(String username);
    
    /**
     * 根据标签查询叶片等级记录
     * @param label 标签
     * @return 记录列表
     */
    List<LeafGradeRecords> selectByLabel(String label);
    
    /**
     * 根据AI模型查询叶片等级记录
     * @param ai AI模型
     * @return 记录列表
     */
    List<LeafGradeRecords> selectByAi(String ai);
    
    /**
     * 根据置信度范围查询叶片等级记录
     * @param minConfidence 最小置信度
     * @param maxConfidence 最大置信度
     * @return 记录列表
     */
    List<LeafGradeRecords> selectByConfidenceRange(String minConfidence, String maxConfidence);
    
    /**
     * 根据时间范围查询叶片等级记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 记录列表
     */
    List<LeafGradeRecords> selectByTimeRange(String startTime, String endTime);
    
    /**
     * 根据权重查询叶片等级记录
     * @param weight 权重
     * @return 记录列表
     */
    List<LeafGradeRecords> selectByWeight(String weight);
    
    /**
     * 根据建议查询叶片等级记录
     * @param suggestion 建议
     * @return 记录列表
     */
    List<LeafGradeRecords> selectBySuggestion(String suggestion);
    
    /**
     * 插入叶片等级记录
     * @param record 记录信息
     * @return 影响行数
     */
    int insert(LeafGradeRecords record);
    
    /**
     * 更新叶片等级记录
     * @param record 记录信息
     * @return 影响行数
     */
    int update(LeafGradeRecords record);
    
    /**
     * 根据ID删除叶片等级记录
     * @param id 记录ID
     * @return 影响行数
     */
    int deleteById(Integer id);
    
    /**
     * 批量删除叶片等级记录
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
     * 根据输入图片路径查询记录
     * @param inputImg 输入图片路径
     * @return 记录信息
     */
    LeafGradeRecords selectByInputImg(String inputImg);
    
    /**
     * 根据输出图片路径查询记录
     * @param outImg 输出图片路径
     * @return 记录信息
     */
    LeafGradeRecords selectByOutImg(String outImg);
}