-- =============================================
-- H2 建表脚本（Spring Boot 自动执行）
-- H2 运行在 MySQL 兼容模式 (MODE=MySQL)
-- =============================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    email VARCHAR(100),
    role VARCHAR(20) NOT NULL DEFAULT 'INTERN',
    avatar_url VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_user_username UNIQUE (username)
);

-- 任务表
CREATE TABLE IF NOT EXISTS task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'TODO',
    priority VARCHAR(10) NOT NULL DEFAULT 'MEDIUM',
    assignee_id BIGINT NOT NULL,
    creator_id BIGINT NOT NULL,
    deadline DATETIME,
    completed_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (assignee_id) REFERENCES sys_user(id),
    FOREIGN KEY (creator_id) REFERENCES sys_user(id)
);

CREATE INDEX IF NOT EXISTS idx_task_status ON task(status);
CREATE INDEX IF NOT EXISTS idx_task_assignee_id ON task(assignee_id);
CREATE INDEX IF NOT EXISTS idx_task_creator_id ON task(creator_id);
CREATE INDEX IF NOT EXISTS idx_task_deadline ON task(deadline);

-- 课表导入批次：同一用户、同一学期、同一班级只保留一份当前课表
CREATE TABLE IF NOT EXISTS timetable_import (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    term VARCHAR(200) NOT NULL,
    class_name VARCHAR(100) NOT NULL,
    source_file_name VARCHAR(255),
    special_notes TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES sys_user(id),
    CONSTRAINT uk_timetable_import_owner_term_class UNIQUE (owner_id, term, class_name)
);

CREATE INDEX IF NOT EXISTS idx_timetable_import_owner ON timetable_import(owner_id);

-- 课表条目：节次、周次与单双周均结构化保存
CREATE TABLE IF NOT EXISTS timetable_entry (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    import_id BIGINT NOT NULL,
    course_name VARCHAR(200) NOT NULL,
    teacher VARCHAR(100),
    classroom VARCHAR(100),
    weekday TINYINT,
    start_period TINYINT,
    end_period TINYINT,
    start_week TINYINT,
    end_week TINYINT,
    week_pattern VARCHAR(10) NOT NULL DEFAULT 'ALL',
    raw_text TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (import_id) REFERENCES timetable_import(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_timetable_entry_import ON timetable_entry(import_id);
CREATE INDEX IF NOT EXISTS idx_timetable_entry_weekday ON timetable_entry(weekday);

-- 资讯表
CREATE TABLE IF NOT EXISTS news (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    summary TEXT,
    content TEXT,
    url VARCHAR(1000),
    source VARCHAR(100),
    published_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_news_url UNIQUE (url)
);

CREATE INDEX IF NOT EXISTS idx_news_source ON news(source);
CREATE INDEX IF NOT EXISTS idx_news_published_at ON news(published_at);

-- 任务-资讯关联表
CREATE TABLE IF NOT EXISTS task_news (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    news_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (task_id) REFERENCES task(id) ON DELETE CASCADE,
    FOREIGN KEY (news_id) REFERENCES news(id) ON DELETE CASCADE,
    CONSTRAINT uk_task_news UNIQUE (task_id, news_id)
);
