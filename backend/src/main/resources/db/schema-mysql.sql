-- =============================================
-- MySQL 8.0 建表脚本
-- 使用方式：手动在 MySQL 客户端执行
-- mysql -u root -p < schema-mysql.sql
-- =============================================

CREATE DATABASE IF NOT EXISTS taskmanager
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE taskmanager;

-- 用户表
DROP TABLE IF EXISTS timetable_entry;
DROP TABLE IF EXISTS timetable_import;
DROP TABLE IF EXISTS task_news;
DROP TABLE IF EXISTS news;
DROP TABLE IF EXISTS task;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL COMMENT 'BCrypt 加密',
    real_name VARCHAR(50) NOT NULL COMMENT '展示名称',
    email VARCHAR(100),
    role VARCHAR(20) NOT NULL DEFAULT 'INTERN' COMMENT 'MENTOR / INTERN',
    avatar_url VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_sys_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 任务表
CREATE TABLE task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '任务标题',
    description TEXT COMMENT '任务描述',
    status VARCHAR(20) NOT NULL DEFAULT 'TODO' COMMENT 'TODO / IN_PROGRESS / DONE',
    priority VARCHAR(10) NOT NULL DEFAULT 'MEDIUM' COMMENT 'HIGH / MEDIUM / LOW',
    assignee_id BIGINT NOT NULL COMMENT '负责人ID',
    creator_id BIGINT NOT NULL COMMENT '创建人ID',
    deadline DATETIME COMMENT '到期日期',
    completed_at DATETIME COMMENT '完成时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_task_status (status),
    INDEX idx_task_assignee_id (assignee_id),
    INDEX idx_task_creator_id (creator_id),
    INDEX idx_task_deadline (deadline),
    FOREIGN KEY (assignee_id) REFERENCES sys_user(id),
    FOREIGN KEY (creator_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务表';

-- 课表导入批次
CREATE TABLE timetable_import (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT NOT NULL COMMENT '课表所属用户ID',
    term VARCHAR(200) NOT NULL COMMENT '学期名称',
    class_name VARCHAR(100) NOT NULL COMMENT '班级列名称',
    source_file_name VARCHAR(255) COMMENT '原始文件名',
    special_notes TEXT COMMENT '无法结构化的特别安排原文',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_timetable_import_owner_term_class (owner_id, term, class_name),
    INDEX idx_timetable_import_owner (owner_id),
    FOREIGN KEY (owner_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户课表导入批次';

-- 课表条目
CREATE TABLE timetable_entry (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    import_id BIGINT NOT NULL COMMENT '课表导入批次ID',
    course_name VARCHAR(200) NOT NULL COMMENT '课程名称',
    teacher VARCHAR(100) COMMENT '教师',
    classroom VARCHAR(100) COMMENT '上课地点',
    weekday TINYINT COMMENT '星期，1=周一至7=周日',
    start_period TINYINT COMMENT '开始节次',
    end_period TINYINT COMMENT '结束节次',
    start_week TINYINT COMMENT '起始周',
    end_week TINYINT COMMENT '结束周',
    week_pattern VARCHAR(10) NOT NULL DEFAULT 'ALL' COMMENT 'ALL / ODD / EVEN',
    raw_text TEXT COMMENT '来源单元格原文',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_timetable_entry_import (import_id),
    INDEX idx_timetable_entry_weekday (weekday),
    FOREIGN KEY (import_id) REFERENCES timetable_import(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课表课程条目';

-- 资讯表
CREATE TABLE news (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(500) NOT NULL COMMENT '资讯标题',
    summary TEXT COMMENT '摘要',
    content TEXT COMMENT '全文',
    url VARCHAR(1000) COMMENT '来源链接',
    source VARCHAR(100) COMMENT '来源名称',
    published_at DATETIME COMMENT '原发布时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    UNIQUE KEY uk_news_url (url),
    INDEX idx_news_source (source),
    INDEX idx_news_published_at (published_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资讯表';

-- 任务-资讯关联表
CREATE TABLE task_news (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL COMMENT '任务ID',
    news_id BIGINT NOT NULL COMMENT '资讯ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_task_news (task_id, news_id),
    FOREIGN KEY (task_id) REFERENCES task(id) ON DELETE CASCADE,
    FOREIGN KEY (news_id) REFERENCES news(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务-资讯关联表';


