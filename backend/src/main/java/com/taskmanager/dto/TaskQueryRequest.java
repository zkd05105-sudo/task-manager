package com.taskmanager.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 任务列表查询请求参数
 */
@Data
public class TaskQueryRequest {

    private String status;

    private Long assigneeId;

    private String keyword;

    private String priority;

    private LocalDateTime deadlineStart;

    private LocalDateTime deadlineEnd;

    private int page = 1;

    private int pageSize = 10;
}

