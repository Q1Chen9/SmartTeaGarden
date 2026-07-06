package com.chayuan.backend.teadiseases.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chayuan.backend.teadiseases.entity.User;

import java.util.List;

/**
 * 用户数据访问层接口
 */
public interface UserDao {
    
    /**
     * 分页查询用户
     * @param pageNum 页码
     * @param pageSize 页面大小
     * @param search 搜索关键词
     * @return 分页结果
     */
    Page<User> selectPage(Integer pageNum, Integer pageSize, String search);
    
    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    User selectByUsername(String username);
    
    /**
     * 根据用户名查询密码
     * @param username 用户名
     * @return 用户信息（包含密码）
     */
    User selectPasswordByUsername(String username);
    
    /**
     * 查询所有用户
     * @return 用户列表
     */
    List<User> selectAll();
    
    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    User selectById(Integer id);
    
    /**
     * 插入用户
     * @param user 用户信息
     * @return 影响行数
     */
    int insert(User user);
    
    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 影响行数
     */
    int update(User user);
    
    /**
     * 根据ID删除用户
     * @param id 用户ID
     * @return 影响行数
     */
    int deleteById(Integer id);
    
    /**
     * 根据角色查询用户
     * @param role 角色
     * @return 用户列表
     */
    List<User> selectByRole(String role);
    
    /**
     * 根据邮箱查询用户
     * @param email 邮箱
     * @return 用户信息
     */
    User selectByEmail(String email);
    
    /**
     * 根据电话查询用户
     * @param tel 电话
     * @return 用户信息
     */
    User selectByTel(String tel);
    
    /**
     * 检查用户名是否存在
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查邮箱是否存在
     * @param email 邮箱
     * @return 是否存在
     */
    boolean existsByEmail(String email);
}