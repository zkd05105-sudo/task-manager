package com.taskmanager.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 创建任务请求
 * assigneeId: MENTOR 必填，INTERN 强制设为自己
 */
@Data
public class TaskCreateRequest {
    @NotBlank(message = "任务标题不能为空")
    private String title;

    private String description;

    private String priority = "MEDIUM";

    private Long assigneeId;

    private LocalDateTime deadline;
}

