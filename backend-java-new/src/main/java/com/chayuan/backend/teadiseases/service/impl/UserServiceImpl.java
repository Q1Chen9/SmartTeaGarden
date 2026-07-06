package com.chayuan.backend.teadiseases.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chayuan.backend.teadiseases.entity.User;
import com.chayuan.backend.teadiseases.mapper.UserMapper;
import com.chayuan.backend.teadiseases.service.UserService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {
    
    @Resource
    private UserMapper userMapper;
    
    @Override
    public Page<User> findPage(Integer pageNum, Integer pageSize, String search) {
        LambdaQueryWrapper<User> wrapper = Wrappers.<User>lambdaQuery();
        wrapper.orderByDesc(User::getId);
        if (StrUtil.isNotBlank(search)) {
            wrapper.like(User::getUsername, search)
                   .or()
                   .like(User::getName, search)
                   .or()
                   .like(User::getEmail, search);
        }
        return userMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }
    
    @Override
    public User getByUsername(String username) {
        return userMapper.selectByUsername(username);
    }
    
    @Override
    public List<User> getAllUsers() {
        return userMapper.selectList(null);
    }
    
    @Override
    public User login(String username, String password) {
        User user = userMapper.selectByName(username);
        if (user != null && password.equals(user.getPassword())) {
            return user;
        }
        return null;
    }
    
    @Override
    public boolean register(User user) {
        // 检查用户名是否已存在
        User existingUser = userMapper.selectByUsername(user.getUsername());
        if (existingUser != null) {
            return false;
        }
        
        // 设置注册时间
        user.setTime(new Date());
        
        // 设置默认角色
        if (StrUtil.isBlank(user.getRole())) {
            user.setRole("user");
        }
        
        return userMapper.insert(user) > 0;
    }
    
    @Override
    public boolean updateUser(User user) {
        return userMapper.updateById(user) > 0;
    }
    
    @Override
    public boolean deleteUser(Integer id) {
        return userMapper.deleteById(id) > 0;
    }
    
    @Override
    public boolean saveUser(User user) {
        if (user.getId() == null) {
            // 新增用户
            user.setTime(new Date());
            if (StrUtil.isBlank(user.getRole())) {
                user.setRole("user");
            }
            return userMapper.insert(user) > 0;
        } else {
            // 更新用户
            return userMapper.updateById(user) > 0;
        }
    }
    
    @Override
    public User getUserById(Integer id) {
        return userMapper.selectById(id);
    }
}