package com.taskmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taskmanager.common.BusinessException;
import com.taskmanager.common.PageResult;
import com.taskmanager.dto.*;
import com.taskmanager.entity.News;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.TaskNews;
import com.taskmanager.entity.User;
import com.taskmanager.enums.TaskStatus;
import com.taskmanager.enums.UserRole;
import com.taskmanager.mapper.NewsMapper;
import com.taskmanager.mapper.TaskMapper;
import com.taskmanager.mapper.TaskNewsMapper;
import com.taskmanager.mapper.UserMapper;
import com.taskmanager.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 任务服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskMapper taskMapper;
    private final UserMapper userMapper;
    private final TaskNewsMapper taskNewsMapper;
    private final NewsMapper newsMapper;

    /**
     * 从 SecurityContextHolder 获取当前登录用户
     */
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new BusinessException(401, "未登录");
        }
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, auth.getName())
        );
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        return user;
    }

    @Override
    public PageResult<TaskVO> listTasks(TaskQueryRequest query) {
        User currentUser = getCurrentUser();
        boolean isIntern = UserRole.INTERN.name().equals(currentUser.getRole());

        LambdaQueryWrapper<Task> wrapper = Wrappers.<Task>lambdaQuery();

        // 实习生只能看到自己负责的任务
        if (isIntern) {
            wrapper.eq(Task::getAssigneeId, currentUser.getId());
        } else {
            // 导师：如果指定了负责人，则按负责人筛选
            if (query.getAssigneeId() != null) {
                wrapper.eq(Task::getAssigneeId, query.getAssigneeId());
            }
        }

        // 状态筛选
        if (query.getStatus() != null && !query.getStatus().isBlank()) {
            wrapper.eq(Task::getStatus, query.getStatus());
        }

        // 优先级筛选
        if (query.getPriority() != null && !query.getPriority().isBlank()) {
            wrapper.eq(Task::getPriority, validatePriority(query.getPriority()));
        }

        // 关键词搜索（标题或描述）
        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            String keyword = query.getKeyword();
            wrapper.and(w -> w.like(Task::getTitle, keyword)
                    .or()
                    .like(Task::getDescription, keyword));
        }

        // 到期日期范围筛选
        if (query.getDeadlineStart() != null) {
            wrapper.ge(Task::getDeadline, query.getDeadlineStart());
        }
        if (query.getDeadlineEnd() != null) {
            wrapper.le(Task::getDeadline, query.getDeadlineEnd());
        }

        // 按创建时间降序排列
        wrapper.orderByDesc(Task::getCreatedAt);

        // 分页查询
        Page<Task> page = new Page<>(query.getPage(), query.getPageSize());
        Page<Task> resultPage = taskMapper.selectPage(page, wrapper);

        // 转换为 TaskVO
        List<TaskVO> records = resultPage.getRecords().stream()
                .map(this::convertToTaskVO)
                .collect(Collectors.toList());

        return PageResult.of(records, resultPage.getTotal(), resultPage.getCurrent(), resultPage.getSize());
    }

    @Override
    public TaskVO getTaskById(Long id) {
        User currentUser = getCurrentUser();
        boolean isIntern = UserRole.INTERN.name().equals(currentUser.getRole());

        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        // 实习生只能查看自己负责的任务
        if (isIntern && !task.getAssigneeId().equals(currentUser.getId())) {
            throw new BusinessException(403, "无权查看此任务");
        }

        return convertToTaskVO(task);
    }

    @Override
    @Transactional
    public TaskVO createTask(TaskCreateRequest request) {
        User currentUser = getCurrentUser();
        boolean isIntern = UserRole.INTERN.name().equals(currentUser.getRole());

        // 校验优先级
        String priority = validatePriority(request.getPriority());

        // 验证负责人
        Long assigneeId;
        if (isIntern) {
            assigneeId = currentUser.getId();
        } else {
            if (request.getAssigneeId() == null) {
                throw new BusinessException("负责人不能为空");
            }
            if (userMapper.selectById(request.getAssigneeId()) == null) {
                throw new BusinessException("指定的负责人不存在");
            }
            assigneeId = request.getAssigneeId();
        }

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(TaskStatus.TODO.name());
        task.setPriority(priority);
        task.setAssigneeId(assigneeId);
        task.setCreatorId(currentUser.getId());
        task.setDeadline(request.getDeadline());

        taskMapper.insert(task);

        log.info("用户 {} 创建了任务 [{}], 负责人ID: {}", currentUser.getUsername(), task.getTitle(), assigneeId);
        return convertToTaskVO(task);
    }

    @Override
    @Transactional
    public TaskVO updateTask(Long id, TaskUpdateRequest request) {
        User currentUser = getCurrentUser();
        boolean isIntern = UserRole.INTERN.name().equals(currentUser.getRole());
        boolean isMentor = UserRole.MENTOR.name().equals(currentUser.getRole());

        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        // 权限检查：只有创建者或导师可以编辑
        boolean isCreator = task.getCreatorId().equals(currentUser.getId());
        if (!isCreator && !isMentor) {
            throw new BusinessException(403, "无权修改此任务");
        }

        // 更新字段
        // 实习生：忽略 title 和 assigneeId（不允许修改这两个字段）
        if (request.getTitle() != null && !isIntern) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getPriority() != null) {
            task.setPriority(validatePriority(request.getPriority()));
        }
        if (request.getAssigneeId() != null && !isIntern) {
            // 验证新的负责人是否存在
            if (userMapper.selectById(request.getAssigneeId()) == null) {
                throw new BusinessException("指定的负责人不存在");
            }
            task.setAssigneeId(request.getAssigneeId());
        }
        if (request.getDeadline() != null) {
            task.setDeadline(request.getDeadline());
        }

        taskMapper.updateById(task);

        log.info("用户 {} 更新了任务 [{}]", currentUser.getUsername(), task.getTitle());
        return convertToTaskVO(task);
    }

    @Override
    @Transactional
    public TaskVO updateStatus(Long id, TaskStatusRequest request) {
        User currentUser = getCurrentUser();
        boolean isIntern = UserRole.INTERN.name().equals(currentUser.getRole());

        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        // 实习生只能修改自己负责的任务状态
        if (isIntern && !task.getAssigneeId().equals(currentUser.getId())) {
            throw new BusinessException(403, "无权修改此任务状态");
        }

        // 验证状态值是否合法
        String newStatus = request.getStatus().toUpperCase();
        try {
            TaskStatus.valueOf(newStatus);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("无效的任务状态: " + request.getStatus() + "，有效值为 TODO / IN_PROGRESS / DONE");
        }

        // 更新状态
        task.setStatus(newStatus);

        // 如果状态为 DONE，设置完成时间；否则清空完成时间
        if (TaskStatus.DONE.name().equals(newStatus)) {
            task.setCompletedAt(LocalDateTime.now());
        } else {
            task.setCompletedAt(null);
        }

        taskMapper.updateById(task);

        log.info("用户 {} 将任务 [{}] 状态更新为 {}", currentUser.getUsername(), task.getTitle(), newStatus);
        return convertToTaskVO(task);
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        User currentUser = getCurrentUser();
        boolean isIntern = UserRole.INTERN.name().equals(currentUser.getRole());

        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        // INTERN 不允许删除任何任务
        if (isIntern) {
            throw new BusinessException(403, "实习生无权删除任务");
        }

        // MENTOR 可以删除任意任务：先删除关联数据
        taskNewsMapper.delete(
                new LambdaQueryWrapper<TaskNews>().eq(TaskNews::getTaskId, id)
        );
        taskMapper.deleteById(id);

        log.info("用户 {} 删除了任务 [{}]", currentUser.getUsername(), task.getTitle());
    }

    /**
     * 校验优先级值是否合法
     */
    private String validatePriority(String priority) {
        if (priority == null) return "MEDIUM";
        String upper = priority.toUpperCase();
        try {
            com.taskmanager.enums.Priority.valueOf(upper);
            return upper;
        } catch (IllegalArgumentException e) {
            throw new BusinessException("无效的优先级: " + priority + "，有效值为 HIGH / MEDIUM / LOW");
        }
    }

    @Override
    public String exportTasksToCsv(TaskQueryRequest query) {
        PageResult<TaskVO> result = listTasks(query);
        StringBuilder sb = new StringBuilder();
        sb.append('﻿'); // UTF-8 BOM for Excel
        sb.append("标题,状态,优先级,负责人,创建人,到期日期,创建时间\n");
        for (TaskVO t : result.getRecords()) {
            sb.append(escapeCsv(t.getTitle())).append(",");
            sb.append(statusLabel(t.getStatus())).append(",");
            sb.append(t.getPriority()).append(",");
            sb.append(escapeCsv(t.getAssigneeName())).append(",");
            sb.append(escapeCsv(t.getCreatorName())).append(",");
            sb.append(t.getDeadline() != null ? t.getDeadline().toString() : "").append(",");
            sb.append(t.getCreatedAt() != null ? t.getCreatedAt().toString() : "").append("\n");
        }
        return sb.toString();
    }

    private String escapeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private String statusLabel(String s) {
        return switch (s) {
            case "TODO" -> "待办";
            case "IN_PROGRESS" -> "进行中";
            case "DONE" -> "已完成";
            default -> s;
        };
    }

    /**
     * 将 Task 实体转换为 TaskVO（含负责人姓名、创建者姓名、关联资讯）
     */
    private TaskVO convertToTaskVO(Task task) {
        // 获取负责人姓名
        String assigneeName = null;
        if (task.getAssigneeId() != null) {
            User assignee = userMapper.selectById(task.getAssigneeId());
            assigneeName = assignee != null ? assignee.getRealName() : null;
        }

        // 获取创建者姓名
        String creatorName = null;
        if (task.getCreatorId() != null) {
            User creator = userMapper.selectById(task.getCreatorId());
            creatorName = creator != null ? creator.getRealName() : null;
        }

        // 获取关联资讯
        List<NewsSimpleVO> linkedNews = Collections.emptyList();
        if (task.getId() != null) {
            List<TaskNews> taskNewsList = taskNewsMapper.selectList(
                    new LambdaQueryWrapper<TaskNews>().eq(TaskNews::getTaskId, task.getId())
            );
            if (!taskNewsList.isEmpty()) {
                linkedNews = new ArrayList<>();
                for (TaskNews tn : taskNewsList) {
                    News news = newsMapper.selectById(tn.getNewsId());
                    if (news != null) {
                        linkedNews.add(NewsSimpleVO.builder()
                                .id(news.getId())
                                .title(news.getTitle())
                                .summary(news.getSummary())
                                .url(news.getUrl())
                                .source(news.getSource())
                                .publishedAt(news.getPublishedAt())
                                .build());
                    }
                }
            }
        }

        return TaskVO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .assigneeId(task.getAssigneeId())
                .assigneeName(assigneeName)
                .creatorId(task.getCreatorId())
                .creatorName(creatorName)
                .deadline(task.getDeadline())
                .completedAt(task.getCompletedAt())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .linkedNews(linkedNews)
                .build();
    }
}

