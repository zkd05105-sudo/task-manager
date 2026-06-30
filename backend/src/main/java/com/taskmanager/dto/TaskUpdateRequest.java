package com.taskmanager.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskUpdateRequest {
    private String title;
    private String description;
    private String priority;
    private Long assigneeId;
    private LocalDateTime deadline;
}

