package com.taskmanager.config;

import com.taskmanager.entity.News;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.TaskNews;
import com.taskmanager.entity.User;
import com.taskmanager.enums.Priority;
import com.taskmanager.enums.TaskStatus;
import com.taskmanager.enums.UserRole;
import com.taskmanager.mapper.NewsMapper;
import com.taskmanager.mapper.TaskMapper;
import com.taskmanager.mapper.TaskNewsMapper;
import com.taskmanager.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 数据初始化器
 * 预置演示账号、任务、资讯和任务资讯关联数据。
 *
 * 执行条件：sys_user 表为空时自动插入，避免重复初始化。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final TaskMapper taskMapper;
    private final NewsMapper newsMapper;
    private final TaskNewsMapper taskNewsMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userMapper.selectCount(null) > 0) {
            log.info("数据库已有用户数据，跳过初始化");
            return;
        }

        log.info("========== 开始初始化演示数据 ==========");

        User mentor = createUser("mentor", "导师用户", null, UserRole.MENTOR);
        User intern = createUser("intern", "实习生用户", null, UserRole.INTERN);
        User intern2 = createUser("intern2", "前端实习生", null, UserRole.INTERN);
        User intern3 = createUser("intern3", "后端实习生", null, UserRole.INTERN);
        User mentor2 = createUser("mentor2", "项目导师", null, UserRole.MENTOR);

        log.info("预置用户完成: mentor/123456, intern/123456, intern2/123456, intern3/123456, mentor2/123456");

        LocalDateTime now = LocalDateTime.now();

        Task t1 = createTask("完成登录接口联调", "联调登录接口、JWT 返回结构和前端登录态保存逻辑。", TaskStatus.DONE, Priority.HIGH, intern.getId(), mentor.getId(), now.minusDays(5));
        Task t2 = createTask("实现任务 CRUD 接口", "完成任务创建、查询、编辑、删除和分页查询接口。", TaskStatus.DONE, Priority.HIGH, intern.getId(), mentor.getId(), now.minusDays(4));
        Task t3 = createTask("设计任务表数据库结构", "整理 task、news、task_news 表结构和索引设计。", TaskStatus.DONE, Priority.MEDIUM, intern2.getId(), mentor.getId(), now.minusDays(3));
        Task t4 = createTask("整理 README 运行说明", "补充 H2 默认启动、MySQL 切换和默认账号说明。", TaskStatus.DONE, Priority.LOW, intern3.getId(), mentor.getId(), now.minusDays(2));
        Task t5 = createTask("编写 AI 使用说明文档", "记录 AI 辅助开发、人工审查和修正过程。", TaskStatus.DONE, Priority.LOW, intern3.getId(), mentor2.getId(), now.minusDays(1));

        Task t6 = createTask("完善 JWT 权限校验", "检查 /api/auth/me、任务详情和资讯关联接口的鉴权边界。", TaskStatus.IN_PROGRESS, Priority.HIGH, intern.getId(), mentor.getId(), now.plusDays(1));
        Task t7 = createTask("实现 Dashboard 统计接口", "统计任务状态、优先级、完成率、即将到期和逾期任务。", TaskStatus.IN_PROGRESS, Priority.HIGH, intern2.getId(), mentor.getId(), now.plusDays(2));
        Task t8 = createTask("优化任务管理页面布局", "修复任务页内容区不铺满、筛选栏拥挤和表格视觉层级问题。", TaskStatus.IN_PROGRESS, Priority.MEDIUM, intern3.getId(), mentor.getId(), now.plusDays(3));
        Task t9 = createTask("接入实时技术资讯模块", "接入 Dev.to API，补充缓存和 Mock 兜底逻辑。", TaskStatus.IN_PROGRESS, Priority.MEDIUM, intern2.getId(), mentor2.getId(), now.plusDays(2));
        Task t10 = createTask("实现 CSV 导出功能", "导出当前页任务数据，处理中文 BOM 和字段格式。", TaskStatus.IN_PROGRESS, Priority.MEDIUM, intern.getId(), mentor.getId(), now.plusDays(5));

        Task t11 = createTask("修复实习生越权访问问题", "构造接口请求验证实习生不能查看或操作他人任务。", TaskStatus.TODO, Priority.HIGH, intern.getId(), mentor.getId(), now.minusDays(2));
        Task t12 = createTask("修复任务编辑弹窗回填问题", "检查编辑模式下标题、优先级、负责人和到期日期回填。", TaskStatus.TODO, Priority.HIGH, intern2.getId(), mentor.getId(), now.minusDays(1));
        Task t13 = createTask("完善任务到期日期提醒", "统一 Dashboard 与任务列表的逾期、即将到期判断口径。", TaskStatus.TODO, Priority.HIGH, intern3.getId(), mentor.getId(), now.plusHours(20));
        Task t14 = createTask("实现资讯搜索和刷新功能", "优化资讯搜索、刷新按钮 loading 和失败兜底提示。", TaskStatus.TODO, Priority.MEDIUM, intern2.getId(), mentor2.getId(), now.plusDays(2));
        Task t15 = createTask("完成任务与资讯关联功能", "支持任务详情查看关联资讯，并在后端校验关联权限。", TaskStatus.TODO, Priority.MEDIUM, intern.getId(), mentor.getId(), now.plusDays(3));
        Task t16 = createTask("优化前端登录页视觉效果", "提升登录页清爽蓝白视觉、输入框层级和登录卡片质感。", TaskStatus.TODO, Priority.LOW, intern3.getId(), mentor.getId(), now.plusDays(5));
        Task t17 = createTask("测试 H2 与 MySQL 脚本兼容性", "分别检查 H2 自动建表和 MySQL 手动建表脚本字段一致性。", TaskStatus.TODO, Priority.MEDIUM, intern2.getId(), mentor.getId(), now.plusDays(7));
        Task t18 = createTask("优化任务卡片视图", "让卡片视图在宽屏下自动铺开，并保持标题、标签和按钮层级清晰。", TaskStatus.TODO, Priority.LOW, intern.getId(), mentor2.getId(), now.plusDays(6));
        Task t19 = createTask("完善优先级筛选功能", "验证 HIGH、MEDIUM、LOW 筛选参数在前后端贯通。", TaskStatus.TODO, Priority.MEDIUM, intern3.getId(), mentor.getId(), now.plusDays(8));
        Task t20 = createTask("修复 Dashboard 图表空数据显示", "处理无任务或单一状态数据时 ECharts 初始化和空状态展示。", TaskStatus.TODO, Priority.LOW, intern2.getId(), mentor.getId(), null);
        Task t21 = createTask("补充实时资讯模块兜底逻辑", "当外部 API 不可用时使用缓存或 Mock 数据保证演示稳定。", TaskStatus.TODO, Priority.MEDIUM, intern.getId(), mentor2.getId(), null);
        Task t22 = createTask("整理数据库初始化脚本", "补充演示数据，覆盖状态、优先级、到期提醒和资讯关联场景。", TaskStatus.TODO, Priority.LOW, intern3.getId(), mentor.getId(), now.plusDays(10));

        News n1 = createNews("Spring Boot 3 中构建 REST API 的几个实践", "介绍 Controller、Service 分层和异常返回处理的常见做法。", "Spring Boot 3 中构建 REST API 的几个实践", "https://spring.io/blog/demo/rest-api-practices", "Spring Blog", now.minusDays(9));
        News n2 = createNews("Spring Security 与 JWT 鉴权边界检查", "梳理无状态认证、token 解析和接口放行范围的注意点。", "Spring Security 与 JWT 鉴权边界检查", "https://spring.io/blog/demo/security-jwt-boundary", "Spring Blog", now.minusDays(8));
        News n3 = createNews("Vue 3 组合式 API 在后台系统中的使用", "说明如何用组合式 API 管理表单、列表和弹窗状态。", "Vue 3 组合式 API 在后台系统中的使用", "https://vuejs.org/blog/demo/composition-admin", "Vue Blog", now.minusDays(7));
        News n4 = createNews("Element Plus 表格和表单的交互细节", "记录表格操作列、表单校验和弹窗布局的一些实践。", "Element Plus 表格和表单的交互细节", "https://element-plus.org/demo/admin-form-table", "Element Plus", now.minusDays(6));
        News n5 = createNews("MySQL 索引设计在任务系统中的应用", "以状态、负责人、到期日期查询为例说明索引设计思路。", "MySQL 索引设计在任务系统中的应用", "https://dev.mysql.com/demo/task-index-design", "MySQL Blog", now.minusDays(5));
        News n6 = createNews("ECharts 在 Dashboard 中的基础用法", "介绍饼图、柱状图和空数据处理的基本配置。", "ECharts 在 Dashboard 中的基础用法", "https://echarts.apache.org/demo/dashboard-basic", "ECharts", now.minusDays(4));
        News n7 = createNews("RESTful API 联调中的字段命名问题", "讨论前后端字段命名、响应结构和错误码约定。", "RESTful API 联调中的字段命名问题", "https://www.infoq.cn/demo/restful-field-naming", "InfoQ", now.minusDays(3));
        News n8 = createNews("前端工程化中的 Vite 构建检查", "介绍 Vite build、代理配置和构建产物检查。", "前端工程化中的 Vite 构建检查", "https://dev.to/demo/vite-build-checklist", "Dev.to", now.minusDays(2));
        News n9 = createNews("AI 辅助编程后的代码审查清单", "强调权限、异常处理、构建验证和文档一致性检查。", "AI 辅助编程后的代码审查清单", "https://www.infoq.cn/demo/ai-code-review-checklist", "InfoQ", now.minusDays(1));
        News n10 = createNews("后台系统 CSV 导出的低风险实现", "说明当前页导出、UTF-8 BOM 和字段转义处理。", "后台系统 CSV 导出的低风险实现", "https://dev.to/demo/csv-export-admin", "Dev.to", now.minusHours(12));

        linkNews(t2, n1);
        linkNews(t6, n2);
        linkNews(t8, n3);
        linkNews(t8, n4);
        linkNews(t3, n5);
        linkNews(t7, n6);
        linkNews(t10, n10);
        linkNews(t12, n4);
        linkNews(t14, n8);
        linkNews(t15, n7);
        linkNews(t20, n6);
        linkNews(t22, n9);

        log.info("示例任务创建完成: 共 22 条，覆盖 TODO / IN_PROGRESS / DONE 与 HIGH / MEDIUM / LOW");
        log.info("示例资讯创建完成: 共 10 条，任务资讯关联 12 条");
        log.info("========== 演示数据初始化完成 ==========");
    }

    private User createUser(String username, String realName, String email, UserRole role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRealName(realName);
        user.setEmail(email);
        user.setRole(role.name());
        userMapper.insert(user);
        return user;
    }

    private Task createTask(String title, String description, TaskStatus status, Priority priority, Long assigneeId, Long creatorId, LocalDateTime deadline) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus(status.name());
        task.setPriority(priority.name());
        task.setAssigneeId(assigneeId);
        task.setCreatorId(creatorId);
        task.setDeadline(deadline);
        task.setCompletedAt(status == TaskStatus.DONE ? LocalDateTime.now() : null);
        taskMapper.insert(task);
        return task;
    }

    private News createNews(String title, String summary, String content, String url, String source, LocalDateTime publishedAt) {
        News news = new News();
        news.setTitle(title);
        news.setSummary(summary);
        news.setContent(content);
        news.setUrl(url);
        news.setSource(source);
        news.setPublishedAt(publishedAt);
        newsMapper.insert(news);
        return news;
    }

    private void linkNews(Task task, News news) {
        TaskNews taskNews = new TaskNews();
        taskNews.setTaskId(task.getId());
        taskNews.setNewsId(news.getId());
        taskNewsMapper.insert(taskNews);
    }
}


