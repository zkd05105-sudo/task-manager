package com.taskmanager.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 任务-资讯关联实体 — task_news 表
 */
@Data
@TableName("task_news")
public class TaskNews {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;

    private Long newsId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}

