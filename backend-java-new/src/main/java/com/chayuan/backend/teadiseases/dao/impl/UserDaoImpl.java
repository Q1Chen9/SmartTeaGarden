package com.chayuan.backend.teadiseases.dao.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chayuan.backend.teadiseases.dao.UserDao;
import com.chayuan.backend.teadiseases.entity.User;
import com.chayuan.backend.teadiseases.mapper.UserMapper;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户数据访问层实现类
 */
@Repository
public class UserDaoImpl implements UserDao {
    
    @Resource
    private UserMapper userMapper;
    
    @Override
    public Page<User> selectPage(Integer pageNum, Integer pageSize, String search) {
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
    public User selectByUsername(String username) {
        return userMapper.selectByUsername(username);
    }
    
    @Override
    public User selectPasswordByUsername(String username) {
        return userMapper.selectByName(username);
    }
    
    @Override
    public List<User> selectAll() {
        return userMapper.selectList(null);
    }
    
    @Override
    public User selectById(Integer id) {
        return userMapper.selectById(id);
    }
    
    @Override
    public int insert(User user) {
        return userMapper.insert(user);
    }
    
    @Override
    public int update(User user) {
        return userMapper.updateById(user);
    }
    
    @Override
    public int deleteById(Integer id) {
        return userMapper.deleteById(id);
    }
    
    @Override
    public List<User> selectByRole(String role) {
        LambdaQueryWrapper<User> wrapper = Wrappers.<User>lambdaQuery();
        wrapper.eq(User::getRole, role);
        return userMapper.selectList(wrapper);
    }
    
    @Override
    public User selectByEmail(String email) {
        LambdaQueryWrapper<User> wrapper = Wrappers.<User>lambdaQuery();
        wrapper.eq(User::getEmail, email);
        return userMapper.selectOne(wrapper);
    }
    
    @Override
    public User selectByTel(String tel) {
        LambdaQueryWrapper<User> wrapper = Wrappers.<User>lambdaQuery();
        wrapper.eq(User::getTel, tel);
        return userMapper.selectOne(wrapper);
    }
    
    @Override
    public boolean existsByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = Wrappers.<User>lambdaQuery();
        wrapper.eq(User::getUsername, username);
        return userMapper.selectCount(wrapper) > 0;
    }
    
    @Override
    public boolean existsByEmail(String email) {
        LambdaQueryWrapper<User> wrapper = Wrappers.<User>lambdaQuery();
        wrapper.eq(User::getEmail, email);
        return userMapper.selectCount(wrapper) > 0;
    }
}