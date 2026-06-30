package com.taskmanager.enums;

/**
 * 任务优先级枚举
 * 全栈统一：HIGH / MEDIUM / LOW
 */
public enum Priority {
    HIGH("高"),
    MEDIUM("中"),
    LOW("低");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

