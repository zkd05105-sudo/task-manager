package com.taskmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    private long totalTasks;
    private long todoCount;
    private long inProgressCount;
    private long doneCount;
    private double completionRate;
    private Map<String, Long> priorityDistribution;  // {"HIGH": 3, "MEDIUM": 5, "LOW": 2}
    private List<DeadlineTask> upcomingDeadlines;   // 未来3天内到期

    private List<DeadlineTask> overdueTasks;         // 已逾期未完成

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeadlineTask {
        private Long id;
        private String title;
        private String status;
        private String priority;
        private String deadline;       // ISO date string
        private boolean overdue;       // 是否已逾期
        private Long daysRemaining;    // 剩余天数，负数 = 已逾期
    }
}

