-- =============================================
-- MySQL 演示数据脚本
-- 使用方式：先执行 schema-mysql.sql，再执行本脚本
-- mysql -u root -p taskmanager < demo-data-mysql.sql
--
-- 说明：所有演示账号密码均为 123456，password 字段为 BCrypt 哈希。
-- 为避免重复插入，本脚本使用 INSERT IGNORE，并固定演示数据 ID。
-- =============================================

USE taskmanager;

INSERT IGNORE INTO sys_user (id, username, password, real_name, email, role) VALUES
(1, 'mentor', '$2a$10$m/NzbNrAOm/9HNZlu8EnZOuTIl.f5udlfqQfbuKQLiRYsSltaEwpO', '导师用户', NULL, 'MENTOR'),
(2, 'intern', '$2a$10$m/NzbNrAOm/9HNZlu8EnZOuTIl.f5udlfqQfbuKQLiRYsSltaEwpO', '实习生用户', NULL, 'INTERN'),
(3, 'intern2', '$2a$10$m/NzbNrAOm/9HNZlu8EnZOuTIl.f5udlfqQfbuKQLiRYsSltaEwpO', '前端实习生', NULL, 'INTERN'),
(4, 'intern3', '$2a$10$m/NzbNrAOm/9HNZlu8EnZOuTIl.f5udlfqQfbuKQLiRYsSltaEwpO', '后端实习生', NULL, 'INTERN'),
(5, 'mentor2', '$2a$10$m/NzbNrAOm/9HNZlu8EnZOuTIl.f5udlfqQfbuKQLiRYsSltaEwpO', '项目导师', NULL, 'MENTOR');

INSERT IGNORE INTO task (id, title, description, status, priority, assignee_id, creator_id, deadline, completed_at) VALUES
(1, '完成登录接口联调', '联调登录接口、JWT 返回结构和前端登录态保存逻辑。', 'DONE', 'HIGH', 2, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY)),
(2, '实现任务 CRUD 接口', '完成任务创建、查询、编辑、删除和分页查询接口。', 'DONE', 'HIGH', 2, 1, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
(3, '设计任务表数据库结构', '整理 task、news、task_news 表结构和索引设计。', 'DONE', 'MEDIUM', 3, 1, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
(4, '整理 README 运行说明', '补充 H2 默认启动、MySQL 切换和默认账号说明。', 'DONE', 'LOW', 4, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(5, '编写 AI 使用说明文档', '记录 AI 辅助开发、人工审查和修正过程。', 'DONE', 'LOW', 4, 5, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(6, '完善 JWT 权限校验', '检查 /api/auth/me、任务详情和资讯关联接口的鉴权边界。', 'IN_PROGRESS', 'HIGH', 2, 1, DATE_ADD(NOW(), INTERVAL 1 DAY), NULL),
(7, '实现 Dashboard 统计接口', '统计任务状态、优先级、完成率、即将到期和逾期任务。', 'IN_PROGRESS', 'HIGH', 3, 1, DATE_ADD(NOW(), INTERVAL 2 DAY), NULL),
(8, '优化任务管理页面布局', '修复任务页内容区不铺满、筛选栏拥挤和表格视觉层级问题。', 'IN_PROGRESS', 'MEDIUM', 4, 1, DATE_ADD(NOW(), INTERVAL 3 DAY), NULL),
(9, '接入实时技术资讯模块', '接入 Dev.to API，补充缓存和 Mock 兜底逻辑。', 'IN_PROGRESS', 'MEDIUM', 3, 5, DATE_ADD(NOW(), INTERVAL 2 DAY), NULL),
(10, '实现 CSV 导出功能', '导出当前页任务数据，处理中文 BOM 和字段格式。', 'IN_PROGRESS', 'MEDIUM', 2, 1, DATE_ADD(NOW(), INTERVAL 5 DAY), NULL),
(11, '修复实习生越权访问问题', '构造接口请求验证实习生不能查看或操作他人任务。', 'TODO', 'HIGH', 2, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), NULL),
(12, '修复任务编辑弹窗回填问题', '检查编辑模式下标题、优先级、负责人和到期日期回填。', 'TODO', 'HIGH', 3, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), NULL),
(13, '完善任务到期日期提醒', '统一 Dashboard 与任务列表的逾期、即将到期判断口径。', 'TODO', 'HIGH', 4, 1, DATE_ADD(NOW(), INTERVAL 20 HOUR), NULL),
(14, '实现资讯搜索和刷新功能', '优化资讯搜索、刷新按钮 loading 和失败兜底提示。', 'TODO', 'MEDIUM', 3, 5, DATE_ADD(NOW(), INTERVAL 2 DAY), NULL),
(15, '完成任务与资讯关联功能', '支持任务详情查看关联资讯，并在后端校验关联权限。', 'TODO', 'MEDIUM', 2, 1, DATE_ADD(NOW(), INTERVAL 3 DAY), NULL),
(16, '优化前端登录页视觉效果', '提升登录页清爽蓝白视觉、输入框层级和登录卡片质感。', 'TODO', 'LOW', 4, 1, DATE_ADD(NOW(), INTERVAL 5 DAY), NULL),
(17, '测试 H2 与 MySQL 脚本兼容性', '分别检查 H2 自动建表和 MySQL 手动建表脚本字段一致性。', 'TODO', 'MEDIUM', 3, 1, DATE_ADD(NOW(), INTERVAL 7 DAY), NULL),
(18, '优化任务卡片视图', '让卡片视图在宽屏下自动铺开，并保持标题、标签和按钮层级清晰。', 'TODO', 'LOW', 2, 5, DATE_ADD(NOW(), INTERVAL 6 DAY), NULL),
(19, '完善优先级筛选功能', '验证 HIGH、MEDIUM、LOW 筛选参数在前后端贯通。', 'TODO', 'MEDIUM', 4, 1, DATE_ADD(NOW(), INTERVAL 8 DAY), NULL),
(20, '修复 Dashboard 图表空数据显示', '处理无任务或单一状态数据时 ECharts 初始化和空状态展示。', 'TODO', 'LOW', 3, 1, NULL, NULL),
(21, '补充实时资讯模块兜底逻辑', '当外部 API 不可用时使用缓存或 Mock 数据保证演示稳定。', 'TODO', 'MEDIUM', 2, 5, NULL, NULL),
(22, '整理数据库初始化脚本', '补充演示数据，覆盖状态、优先级、到期提醒和资讯关联场景。', 'TODO', 'LOW', 4, 1, DATE_ADD(NOW(), INTERVAL 10 DAY), NULL);

INSERT IGNORE INTO news (id, title, summary, content, url, source, published_at) VALUES
(1, 'Spring Boot 3 中构建 REST API 的几个实践', '介绍 Controller、Service 分层和异常返回处理的常见做法。', 'Spring Boot 3 中构建 REST API 的几个实践', 'https://spring.io/blog/demo/rest-api-practices', 'Spring Blog', DATE_SUB(NOW(), INTERVAL 9 DAY)),
(2, 'Spring Security 与 JWT 鉴权边界检查', '梳理无状态认证、token 解析和接口放行范围的注意点。', 'Spring Security 与 JWT 鉴权边界检查', 'https://spring.io/blog/demo/security-jwt-boundary', 'Spring Blog', DATE_SUB(NOW(), INTERVAL 8 DAY)),
(3, 'Vue 3 组合式 API 在后台系统中的使用', '说明如何用组合式 API 管理表单、列表和弹窗状态。', 'Vue 3 组合式 API 在后台系统中的使用', 'https://vuejs.org/blog/demo/composition-admin', 'Vue Blog', DATE_SUB(NOW(), INTERVAL 7 DAY)),
(4, 'Element Plus 表格和表单的交互细节', '记录表格操作列、表单校验和弹窗布局的一些实践。', 'Element Plus 表格和表单的交互细节', 'https://element-plus.org/demo/admin-form-table', 'Element Plus', DATE_SUB(NOW(), INTERVAL 6 DAY)),
(5, 'MySQL 索引设计在任务系统中的应用', '以状态、负责人、到期日期查询为例说明索引设计思路。', 'MySQL 索引设计在任务系统中的应用', 'https://dev.mysql.com/demo/task-index-design', 'MySQL Blog', DATE_SUB(NOW(), INTERVAL 5 DAY)),
(6, 'ECharts 在 Dashboard 中的基础用法', '介绍饼图、柱状图和空数据处理的基本配置。', 'ECharts 在 Dashboard 中的基础用法', 'https://echarts.apache.org/demo/dashboard-basic', 'ECharts', DATE_SUB(NOW(), INTERVAL 4 DAY)),
(7, 'RESTful API 联调中的字段命名问题', '讨论前后端字段命名、响应结构和错误码约定。', 'RESTful API 联调中的字段命名问题', 'https://www.infoq.cn/demo/restful-field-naming', 'InfoQ', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(8, '前端工程化中的 Vite 构建检查', '介绍 Vite build、代理配置和构建产物检查。', '前端工程化中的 Vite 构建检查', 'https://dev.to/demo/vite-build-checklist', 'Dev.to', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(9, 'AI 辅助编程后的代码审查清单', '强调权限、异常处理、构建验证和文档一致性检查。', 'AI 辅助编程后的代码审查清单', 'https://www.infoq.cn/demo/ai-code-review-checklist', 'InfoQ', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(10, '后台系统 CSV 导出的低风险实现', '说明当前页导出、UTF-8 BOM 和字段转义处理。', '后台系统 CSV 导出的低风险实现', 'https://dev.to/demo/csv-export-admin', 'Dev.to', DATE_SUB(NOW(), INTERVAL 12 HOUR));

INSERT IGNORE INTO task_news (task_id, news_id) VALUES
(2, 1),
(6, 2),
(8, 3),
(8, 4),
(3, 5),
(7, 6),
(10, 10),
(12, 4),
(14, 8),
(15, 7),
(20, 6),
(22, 9);


