package com.chayuan.backend.teadiseases.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@TableName("detection_tasks")
@Data
public class DetectionTask {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private String name;

    private String area;

    private String type;

    @TableField("assignedUser")
    private String assignedUser;

    @TableField("createdAt")
    private Date createdAt;

    @TableField("is_read")
    private boolean isRead;
} 