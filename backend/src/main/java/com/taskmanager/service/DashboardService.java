package com.taskmanager.service;

import com.taskmanager.dto.DashboardStats;

/**
 * 仪表盘服务接口
 */
public interface DashboardService {

    /**
     * 获取仪表盘统计数据
     */
    DashboardStats getStats();
}

