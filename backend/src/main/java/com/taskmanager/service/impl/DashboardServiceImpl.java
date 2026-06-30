package com.taskmanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.taskmanager.common.BusinessException;
import com.taskmanager.dto.DashboardStats;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import com.taskmanager.enums.TaskStatus;
import com.taskmanager.enums.UserRole;
import com.taskmanager.mapper.TaskMapper;
import com.taskmanager.mapper.UserMapper;
import com.taskmanager.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final TaskMapper taskMapper;
    private final UserMapper userMapper;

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
    public DashboardStats getStats() {
        User currentUser = getCurrentUser();
        boolean isMentor = UserRole.MENTOR.name().equals(currentUser.getRole());

        // 导师查看所有任务，实习生只看自己负责的任务
        List<Task> allTasks;
        if (isMentor) {
            allTasks = taskMapper.selectList(null);
        } else {
            LambdaQueryWrapper<Task> wrapper = Wrappers.<Task>lambdaQuery()
                    .eq(Task::getAssigneeId, currentUser.getId());
            allTasks = taskMapper.selectList(wrapper);
        }

        long totalTasks = allTasks.size();
        long todoCount = 0;
        long inProgressCount = 0;
        long doneCount = 0;
        Map<String, Long> priorityDistribution = new HashMap<>();
        priorityDistribution.put("HIGH", 0L);
        priorityDistribution.put("MEDIUM", 0L);
        priorityDistribution.put("LOW", 0L);

        for (Task task : allTasks) {
            String status = task.getStatus();
            if (TaskStatus.TODO.name().equals(status)) {
                todoCount++;
            } else if (TaskStatus.IN_PROGRESS.name().equals(status)) {
                inProgressCount++;
            } else if (TaskStatus.DONE.name().equals(status)) {
                doneCount++;
            }

            String priority = task.getPriority();
            if (priority != null) {
                priorityDistribution.merge(priority.toUpperCase(), 1L, Long::sum);
            }
        }

        double completionRate = totalTasks > 0 ? (double) doneCount / totalTasks : 0.0;

        // 到期日期分析：区分即将到期和已逾期
        List<DashboardStats.DeadlineTask> upcomingDeadlines = new ArrayList<>();
        List<DashboardStats.DeadlineTask> overdueTasks = new ArrayList<>();

        if (!allTasks.isEmpty()) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime threeDaysLater = now.plusDays(3);

            List<Task> deadlineTasks = allTasks.stream()
                    .filter(t -> t.getDeadline() != null)
                    .filter(t -> !TaskStatus.DONE.name().equals(t.getStatus()))
                    .sorted((a, b) -> a.getDeadline().compareTo(b.getDeadline()))
                    .toList();

            for (Task task : deadlineTasks) {
                boolean overdue = task.getDeadline().isBefore(now);
                long daysRemaining = overdue ? -Math.max(1, ChronoUnit.DAYS.between(task.getDeadline().toLocalDate(), now.toLocalDate())) : ChronoUnit.DAYS.between(now.toLocalDate(), task.getDeadline().toLocalDate());

                DashboardStats.DeadlineTask dt = DashboardStats.DeadlineTask.builder()
                        .id(task.getId())
                        .title(task.getTitle())
                        .status(task.getStatus())
                        .priority(task.getPriority())
                        .deadline(task.getDeadline().toString())
                        .overdue(overdue)
                        .daysRemaining(daysRemaining)
                        .build();

                if (overdue) {
                    overdueTasks.add(dt);
                } else if (task.getDeadline().isBefore(threeDaysLater) || task.getDeadline().isEqual(threeDaysLater)) {
                    upcomingDeadlines.add(dt);
                }
            }
        }

        return DashboardStats.builder()
                .totalTasks(totalTasks)
                .todoCount(todoCount)
                .inProgressCount(inProgressCount)
                .doneCount(doneCount)
                .completionRate(completionRate)
                .priorityDistribution(priorityDistribution)
                .upcomingDeadlines(upcomingDeadlines)
                .overdueTasks(overdueTasks)
                .build();
    }
}


