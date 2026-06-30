package com.taskmanager.controller;

import com.taskmanager.common.PageResult;
import com.taskmanager.common.Result;
import com.taskmanager.dto.*;
import com.taskmanager.service.TaskService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 任务控制器
 * RESTful CRUD + 状态流转 + 筛选搜索
 */
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    /** 将前端传来的日期字符串解析为 LocalDateTime */
    private LocalDateTime parseToLocalDateTime(String dateStr, boolean isStart) {
        if (dateStr.contains("T")) {
            return LocalDateTime.parse(dateStr);
        }
        LocalDate date = LocalDate.parse(dateStr);
        return isStart ? date.atStartOfDay() : date.atTime(LocalTime.MAX);
    }

    /** 任务列表（分页 + 筛选） */
    @GetMapping
    public Result<PageResult<TaskVO>> listTasks(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String deadlineStart,
            @RequestParam(required = false) String deadlineEnd,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {

        TaskQueryRequest query = new TaskQueryRequest();
        query.setStatus(status);
        query.setAssigneeId(assigneeId);
        query.setKeyword(keyword);
        query.setPriority(priority);
        if (deadlineStart != null && !deadlineStart.isEmpty()) {
            query.setDeadlineStart(parseToLocalDateTime(deadlineStart, true));
        }
        if (deadlineEnd != null && !deadlineEnd.isEmpty()) {
            query.setDeadlineEnd(parseToLocalDateTime(deadlineEnd, false));
        }
        query.setPage(page);
        query.setPageSize(pageSize);

        PageResult<TaskVO> result = taskService.listTasks(query);
        return Result.ok(result);
    }

    /** 任务详情 */
    @GetMapping("/{id}")
    public Result<TaskVO> getTask(@PathVariable Long id) {
        return Result.ok(taskService.getTaskById(id));
    }

    /** 创建任务 */
    @PostMapping
    public Result<TaskVO> createTask(@Valid @RequestBody TaskCreateRequest request) {
        return Result.ok(taskService.createTask(request));
    }

    /** 编辑任务 */
    @PutMapping("/{id}")
    public Result<TaskVO> updateTask(@PathVariable Long id, @RequestBody TaskUpdateRequest request) {
        return Result.ok(taskService.updateTask(id, request));
    }

    /** 切换任务状态 */
    @PatchMapping("/{id}/status")
    public Result<TaskVO> updateStatus(@PathVariable Long id, @Valid @RequestBody TaskStatusRequest request) {
        return Result.ok(taskService.updateStatus(id, request));
    }

    /** 删除任务 */
    @DeleteMapping("/{id}")
    public Result<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return Result.ok();
    }

    /** 导出任务为 CSV */
    @GetMapping("/export")
    public void exportCsv(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) String keyword,
            HttpServletResponse response) throws IOException {

        TaskQueryRequest query = new TaskQueryRequest();
        query.setStatus(status);
        query.setAssigneeId(assigneeId);
        query.setKeyword(keyword);
        query.setPage(1);
        query.setPageSize(Integer.MAX_VALUE);

        String csv = taskService.exportTasksToCsv(query);

        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=tasks-" + java.time.LocalDate.now() + ".csv");
        response.getWriter().write(csv);
        response.getWriter().flush();
    }
}

