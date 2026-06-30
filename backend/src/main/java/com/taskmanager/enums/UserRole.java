package com.taskmanager.enums;

/**
 * 用户角色枚举
 * 全栈统一：MENTOR / INTERN
 */
public enum UserRole {
    MENTOR("导师"),
    INTERN("实习生");

    private final String label;

    UserRole(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

