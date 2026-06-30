package com.taskmanager.enums;

/**
 * 任务状态枚举
 * 全栈统一：TODO / IN_PROGRESS / DONE
 */
public enum TaskStatus {
    TODO("待办"),
    IN_PROGRESS("进行中"),
    DONE("已完成");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 校验状态流转是否合法
     * 所有 6 种流转方向均允许
     */
    public static boolean isValidTransition(TaskStatus from, TaskStatus to) {
        if (from == null || to == null) return false;
        return from != to; // 只要目标状态不同，都允许
    }
}

