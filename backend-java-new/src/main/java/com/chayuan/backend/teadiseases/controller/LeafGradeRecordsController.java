package com.chayuan.backend.teadiseases.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chayuan.backend.teadiseases.common.Result;
import com.chayuan.backend.teadiseases.entity.LeafGradeRecords;
import com.chayuan.backend.teadiseases.mapper.LeafGradeRecordsMapper;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

@RestController
@RequestMapping("/leafGradeRecords")
public class LeafGradeRecordsController {

    @Resource
    private LeafGradeRecordsMapper leafGradeRecordsMapper;

    @PostMapping
    public Result<?> save(@RequestBody LeafGradeRecords leafGradeRecords) {
        leafGradeRecordsMapper.insert(leafGradeRecords);
        return Result.success();
    }

    @GetMapping
    public Result<?> findPage(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              @RequestParam(defaultValue = "") String search) {
        LambdaQueryWrapper<LeafGradeRecords> wrapper = Wrappers.<LeafGradeRecords>lambdaQuery();
        if (StrUtil.isNotBlank(search)) {
            wrapper.like(LeafGradeRecords::getUsername, search);
        };
        Page<LeafGradeRecords> recordsPage = leafGradeRecordsMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(recordsPage);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        leafGradeRecordsMapper.deleteById(id);
        return Result.success();
    }
}
