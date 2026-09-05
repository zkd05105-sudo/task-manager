# TaskManager

TaskManager 是一个基于 Spring Boot 和 Vue 3 的轻量级团队任务管理系统，支持任务分配、状态流转、角色权限、仪表盘统计、技术资讯展示和 CSV 导出，适合作为全栈项目学习、练习和演示使用。

## 项目简介

系统内置 MENTOR 与 INTERN 两类角色。MENTOR 可以创建、分配和管理团队任务；INTERN 主要查看并处理分配给自己的任务。项目默认使用本地文件型 H2 数据库，开箱即可运行且重启后保留任务与课表；也提供 MySQL 建表脚本和演示数据脚本，便于切换到生产级持久化数据库。

## 功能特性

- 任务创建、查看、编辑、删除
- 任务状态流转：待办、进行中、已完成
- 关键词、状态、负责人、优先级和到期日期筛选
- 高 / 中 / 低优先级展示
- 到期提醒与逾期任务提示
- 表格 / 卡片两种任务视图
- 当前页任务 CSV 导出，支持中文内容
- Dashboard 统计卡片与 ECharts 图表
- Dev.to 技术资讯获取、搜索、刷新和本地兜底
- 任务与资讯关联
- JWT 登录认证与后端权限校验
- 统一 401 / 403 错误处理

## 技术栈

| 层级 | 技术 | 版本 |
| --- | --- | --- |
| 后端框架 | Spring Boot | 3.3.5 |
| 安全认证 | Spring Security + JWT | 6.x / 0.12.6 |
| ORM | MyBatis-Plus | 3.5.5 |
| 数据库 | H2 / MySQL | 默认文件型 H2 |
| 前端框架 | Vue 3 | 3.5 |
| 构建工具 | Vite | 5.4 |
| UI 组件库 | Element Plus | 2.8 |
| 图表 | ECharts | 5.5 |
| 状态管理 | Pinia | 2.2 |
| HTTP 客户端 | Axios | 1.7 |
| 运行环境 | Java 17 / Node.js 18+ | - |

## 项目结构

```text
TaskManager/
├── backend/                     # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/taskmanager/
│       └── resources/
│           ├── application.yml
│           ├── application-mysql.yml
│           └── db/
│               ├── schema-h2.sql
│               ├── schema-mysql.sql
│               └── demo-data-mysql.sql
├── frontend/                    # Vue 3 前端
│   ├── package.json
│   ├── vite.config.js
│   └── src/
├── README.md
├── DESIGN.md
├── AI_USAGE.md
├── FINAL_CHECKLIST.md
├── LICENSE
├── .env.example
├── start-backend.bat
├── start-frontend.bat
└── .gitignore
```

## 快速启动

### 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- 可选：MySQL 8.0

### Windows 脚本启动

项目根目录提供两个启动脚本：

```bat
start-backend.bat
start-frontend.bat
```

建议先启动后端，再启动前端。脚本使用相对路径，会尝试查找系统已安装的 Java、Maven、Node.js，也支持项目内 `.runtime` / `tools` 目录中的便携运行时。

### 后端启动（默认文件型 H2）

```bash
cd backend
mvn clean package -DskipTests
mvn spring-boot:run
# 或：java -jar target/task-manager-1.0.0.jar
```

后端地址：

- API: `http://localhost:8080`
- H2 Console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./data/taskmanager;MODE=MySQL;DB_CLOSE_ON_EXIT=FALSE`
- 用户名: `sa`
- 密码: 留空

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端访问地址：`http://localhost:5173`

Vite 会把 `/api` 请求代理到 `http://localhost:8080`，因此前端启动前请先确认后端已运行。

## 默认演示账号

| 角色 | 用户名 | 密码 | 说明 |
| --- | --- | --- | --- |
| 导师 | `mentor` | `123456` | 可查看全部任务并分配任务 |
| 实习生 | `intern` | `123456` | 只能查看和处理自己的任务 |
| 实习生 | `intern2` | `123456` | 用于演示多成员协作 |
| 实习生 | `intern3` | `123456` | 用于演示多成员协作 |
| 导师 | `mentor2` | `123456` | 用于演示第二位导师 |

## 数据库说明

默认文件型 H2 会在启动时自动建表，并在首次启动、`sys_user` 为空时初始化演示数据。数据库文件保存在后端工作目录下的 `data/`，默认不会随重启丢失。当前演示数据包含 5 个账号、22 条任务、10 条技术资讯和 12 条任务资讯关联，覆盖任务状态、优先级、到期提醒、逾期提醒和权限分配场景。

## 课表导入与 PDF

登录后进入“我的课表”，上传学校导出的 `.xls` 或 `.xlsx` 总课表。系统会先读取可选班级列并展示课程预览；确认后，课程会保存到当前登录用户。再次导入同一学期、同一班级时，只替换该用户已有的对应课表，避免重复记录。

课表支持按周次查看，且会保留课程周次、单双周、教师、地点与原表中的特别安排。点击“导出 PDF”可直接下载当前周课表的 PDF。

如需使用 MySQL：

1. 执行建表脚本：

```bash
mysql -u root -p < backend/src/main/resources/db/schema-mysql.sql
```

2. 可选导入演示数据：

```bash
mysql -u root -p taskmanager < backend/src/main/resources/db/demo-data-mysql.sql
```

3. 复制 `.env.example` 中的变量，根据本地数据库填写 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET`。

4. 使用 MySQL profile 启动：

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
# 或：java -jar target/task-manager-1.0.0.jar --spring.profiles.active=mysql
```

## API 简介

所有接口默认返回统一结构：

```json
{"code":200,"message":"success","data":{}}
```

| 模块 | 接口 | 说明 |
| --- | --- | --- |
| 认证 | `POST /api/auth/login` | 登录并返回 JWT |
| 认证 | `POST /api/auth/register` | 注册普通成员账号 |
| 认证 | `GET /api/auth/me` | 获取当前登录用户 |
| 任务 | `GET /api/tasks` | 分页查询任务，支持筛选 |
| 任务 | `POST /api/tasks` | 创建任务 |
| 任务 | `PUT /api/tasks/{id}` | 编辑任务 |
| 任务 | `PATCH /api/tasks/{id}/status` | 切换任务状态 |
| 任务 | `DELETE /api/tasks/{id}` | 删除任务 |
| Dashboard | `GET /api/dashboard/stats` | 获取任务统计 |
| 资讯 | `GET /api/news` | 查询资讯列表 |
| 资讯 | `POST /api/news/refresh` | 刷新资讯 |
| 资讯关联 | `POST /api/news/{newsId}/link/{taskId}` | 关联任务和资讯 |

## 截图说明

当前仓库未内置截图文件。若后续添加截图，建议放在 `screenshots/` 目录，并确保截图只包含通用演示数据，例如 `TaskManager`、`mentor`、`intern`、localhost 地址和通用任务内容。

截图中不应包含私人姓名、邮箱、本机路径、浏览器收藏栏、聊天记录、真实账号或任何非公开组织信息。

## 开源协议

本项目使用 MIT License，详见 [LICENSE](LICENSE)。

## 注意事项

- 默认配置仅面向本地开发和演示，不建议直接用于生产环境。
- 请在公开部署前替换 `JWT_SECRET`，并使用环境变量管理数据库连接信息。
- `backend/target/`、`frontend/node_modules/`、`frontend/dist/`、IDE 配置、日志和本地临时文件不应纳入仓库。
- CSV 导出为当前页任务数据导出，不是全量数据库导出。
- 资讯模块依赖外部公开 API；网络不可用时会自动使用缓存或本地兜底数据。
