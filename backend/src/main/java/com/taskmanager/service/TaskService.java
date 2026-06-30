package com.taskmanager.service;

import com.taskmanager.common.PageResult;
import com.taskmanager.dto.*;

/**
 * 任务服务接口
 */
public interface TaskService {

    /**
     * 分页查询任务列表
     */
    PageResult<TaskVO> listTasks(TaskQueryRequest query);

    /**
     * 根据ID查询任务详情
     */
    TaskVO getTaskById(Long id);

    /**
     * 创建任务
     */
    TaskVO createTask(TaskCreateRequest request);

    /**
     * 更新任务
     */
    TaskVO updateTask(Long id, TaskUpdateRequest request);

    /**
     * 更新任务状态
     */
    TaskVO updateStatus(Long id, TaskStatusRequest request);

    /**
     * 删除任务
     */
    void deleteTask(Long id);

    /**
     * 导出所有任务为 CSV 字符串
     */
    String exportTasksToCsv(TaskQueryRequest query);
}

