# TaskManager 设计文档

## 1. 设计目标

TaskManager 面向轻量级团队任务协作场景，重点保证登录认证、任务管理、权限控制、Dashboard、技术资讯和 CSV 导出等主流程清晰稳定。默认数据库使用 H2，便于快速体验；同时保留 MySQL 脚本，便于需要持久化数据时切换。

## 2. 系统架构

```mermaid
flowchart LR
    Browser[浏览器] --> Frontend[Vue 3 + Vite 前端 :5173]
    Frontend --> Axios[Axios 请求封装]
    Axios -->|Vite Proxy /api 到 :8080| Backend[Spring Boot REST API]
    Backend --> Security[JWT 鉴权过滤器]
    Security --> Controller[Controller 层]
    Controller --> Service[Service 业务层]
    Service --> Mapper[MyBatis-Plus Mapper]
    Mapper --> DB[(H2 / MySQL)]
    Service --> NewsAPI[Dev.to API]
```

### 2.1 前后端分离

- 前端使用 Vue 3 + Vite，开发端口为 `5173`。
- 后端使用 Spring Boot 3.3.5，默认端口为 `8080`。
- 前端通过 `/api` 代理访问后端，避免在业务代码里写死后端地址。
- 后端统一返回 `Result<T>`，前端 Axios 拦截器统一解包 `Result.data`。

### 2.2 后端分层

| 层 | 主要职责 |
| --- | --- |
| Controller | 接收请求、参数绑定、调用 Service |
| Service | 业务逻辑、权限判断、事务处理、外部 API 调用 |
| Mapper | MyBatis-Plus 数据访问 |
| Entity | 数据库表映射 |
| DTO / VO | 请求和响应数据结构 |
| common | 统一返回体、分页结果、业务异常处理 |

权限判断放在 Service 层，而不是只依赖前端隐藏按钮。这样即使有人直接调用接口，也会经过后端校验。

## 3. 数据库设计

### 3.1 ER 关系

```mermaid
erDiagram
    SYS_USER ||--o{ TASK : "assignee_id"
    SYS_USER ||--o{ TASK : "creator_id"
    TASK ||--o{ TASK_NEWS : "task_id"
    NEWS ||--o{ TASK_NEWS : "news_id"
```

### 3.2 sys_user

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 用户 ID |
| username | VARCHAR(50) UNIQUE | 登录名 |
| password | VARCHAR(255) | BCrypt 密码 |
| real_name | VARCHAR(50) | 展示名称 |
| email | VARCHAR(100) | 示例邮箱 |
| role | VARCHAR(20) | MENTOR / INTERN |
| avatar_url | VARCHAR(255) | 头像地址，当前未重点使用 |
| created_at / updated_at | DATETIME | 创建和更新时间 |

### 3.3 task

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 任务 ID |
| title | VARCHAR(200) | 任务标题 |
| description | TEXT | 任务描述 |
| status | VARCHAR(20) | TODO / IN_PROGRESS / DONE |
| priority | VARCHAR(10) | HIGH / MEDIUM / LOW |
| assignee_id | BIGINT FK | 负责人 |
| creator_id | BIGINT FK | 创建人 |
| deadline | DATETIME | 到期时间 |
| completed_at | DATETIME | 完成时间 |
| created_at / updated_at | DATETIME | 创建和更新时间 |

### 3.4 news

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 资讯 ID |
| title | VARCHAR(500) | 标题 |
| summary | TEXT | 摘要 |
| content | TEXT | 正文，当前主要保留扩展字段 |
| url | VARCHAR(1000) UNIQUE | 来源链接，用于去重 |
| source | VARCHAR(100) | 来源 |
| published_at | DATETIME | 发布时间 |
| created_at | DATETIME | 入库时间 |

### 3.5 task_news

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 关联 ID |
| task_id | BIGINT FK | 任务 ID |
| news_id | BIGINT FK | 资讯 ID |
| created_at | DATETIME | 关联时间 |
| UNIQUE(task_id, news_id) | - | 避免重复关联 |

### 3.6 H2 与 MySQL

H2 用于默认演示运行，Spring Boot 启动时自动执行 `schema-h2.sql` 并初始化种子数据。MySQL 用于需要持久化数据的场景，需要手动执行 `schema-mysql.sql` 并通过 `--spring.profiles.active=mysql` 切换。如需在 MySQL 中导入演示数据，可在建表后执行 `demo-data-mysql.sql`。

### 3.7 演示数据设计

默认 H2 初始化数据覆盖多个常见演示场景：

| 类型 | 数量 | 说明 |
| --- | --- | --- |
| 用户 | 5 个 | 包含 2 个导师账号和 3 个实习生账号，密码均为 `123456`，后端使用 BCrypt 加密 |
| 任务 | 22 条 | 覆盖后端、前端、数据库、联调、文档、Bug 修复、Dashboard、CSV 导出等任务类型 |
| 资讯 | 10 条 | 覆盖 Java、Spring Boot、Vue 3、Element Plus、MySQL、JWT、REST API、Vite、AI 辅助、CSV 导出 |
| 任务资讯关联 | 12 条 | 让任务详情能展示与任务主题相关的参考资讯 |

初始化入口是 `DataInitializer`。它会先判断 `sys_user` 是否为空，只有空库才插入演示数据，避免每次启动重复插入或触发唯一约束冲突。任务数据包含 TODO、IN_PROGRESS、DONE 三种状态，以及 HIGH、MEDIUM、LOW 三种优先级；到期日期覆盖已逾期、3 天内即将到期、较远未来和少量无到期日期任务，方便 Dashboard 和任务列表展示不同状态。

## 4. API 设计

所有接口统一返回：

```json
{"code":200,"message":"success","data":{}}
```

### 4.1 认证接口

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| POST | /api/auth/login | 否 | 登录，返回 token 和用户信息 |
| POST | /api/auth/register | 否 | 注册，后端强制 INTERN |
| GET | /api/auth/me | 是 | 获取当前用户 |

### 4.2 任务接口

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| GET | /api/tasks | 是 | 任务列表，支持分页和筛选 |
| GET | /api/tasks/{id} | 是 | 任务详情，含关联资讯 |
| POST | /api/tasks | 是 | 创建任务 |
| PUT | /api/tasks/{id} | 是 | 编辑任务 |
| PATCH | /api/tasks/{id}/status | 是 | 切换状态 |
| DELETE | /api/tasks/{id} | 是 | 删除任务 |

任务列表支持 `status`、`assigneeId`、`keyword`、`priority`、`deadlineStart`、`deadlineEnd`、`page`、`pageSize`。

### 4.3 Dashboard 接口

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| GET | /api/dashboard/stats | 是 | 返回任务数量、完成率、优先级分布、到期提醒 |

### 4.4 资讯接口

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| GET | /api/news | 是 | 资讯列表，支持搜索和分页 |
| GET | /api/news/{id} | 是 | 资讯详情 |
| POST | /api/news/refresh | 是 | 手动刷新资讯 |
| GET | /api/news/task/{taskId} | 是 | 获取任务关联资讯 |
| POST | /api/news/{newsId}/link/{taskId} | 是 | 关联资讯 |
| DELETE | /api/news/{newsId}/link/{taskId} | 是 | 取消关联 |

## 5. 权限设计

| 操作 | MENTOR | INTERN |
| --- | --- | --- |
| 查看任务列表 | 全部 | 仅自己负责的任务 |
| 查看任务详情 | 全部 | 仅自己负责的任务 |
| 创建任务 | 可指定负责人 | 负责人强制为自己 |
| 编辑任务 | 可编辑任务主要字段 | 不可修改标题和负责人 |
| 切换状态 | 全部任务 | 仅自己负责的任务 |
| 删除任务 | 允许 | 禁止 |
| 查看 Dashboard | 全局统计 | 仅自己的任务统计 |
| 操作资讯关联 | 全部任务 | 仅自己负责的任务 |
| 查看资讯列表 | 允许 | 允许 |

`/api/auth/me` 必须携带 token。登录和注册接口单独放行，其余接口都需要鉴权。

资讯关联也做了后端权限兜底。原因是前端隐藏按钮不能阻止直接构造请求，必须在 Service 层根据当前用户和任务负责人判断是否允许关联。

## 6. 技术资讯模块

资讯模块调用 Dev.to 公开 API，按 java、springboot、javascript、vue、webdev 等标签拉取资讯。外部 API 受网络影响比较明显，因此设计了三层处理：

1. 优先调用 Dev.to API，成功后按 URL 去重入库；
2. 如果 API 不可用但数据库已有数据，则使用缓存数据；
3. 如果 API 不可用且数据库为空，则插入少量本地兜底数据，避免页面空白。

## 7. 前端设计

| 页面 | 路由 | 说明 |
| --- | --- | --- |
| 登录页 | /login | 账号登录和演示账号说明 |
| 仪表盘 | /dashboard | 统计卡片、图表、到期提醒 |
| 任务管理 | /tasks | 筛选、表格/卡片视图、CRUD、CSV 导出 |
| 实时资讯 | /news | 搜索、刷新、资讯卡片 |

前端使用 Axios 拦截器统一携带 JWT，并统一处理 401 / 403。401 会清理本地登录状态并跳转登录页；403 会提示无权限。

当前项目使用按钮切换任务状态，避免拖拽看板带来的额外状态同步和权限判断复杂度。

## 8. 已实现能力

| 能力 | 实现情况 |
| --- | --- |
| 任务优先级 | HIGH / MEDIUM / LOW，前后端校验并有颜色区分 |
| 统计图表 | ECharts 状态饼图和优先级柱状图 |
| 到期日期提醒 | Dashboard 和任务列表中展示即将到期 / 已逾期 |
| 角色权限 | MENTOR 查看全部，INTERN 只看自己 |
| 任务导出 | 前端导出当前页 CSV |

CSV 选择前端当前页导出，主要考虑实现成本和稳定性。它覆盖了常见数据导出需求，也避免引入复杂 Excel 依赖和新的后端接口。

## 9. 开发与验证要点

### 9.1 鉴权范围

只放行 `POST /api/auth/login` 和 `POST /api/auth/register`，其余接口都需要鉴权。

### 9.2 注册角色

注册请求忽略前端传入角色，后端统一设置为 `INTERN`，避免普通注册流程创建高权限账号。

### 9.3 资讯关联权限

`linkTask`、`unlinkTask`、`getNewsByTaskId` 中统一增加任务权限检查，避免成员操作无权限的任务关联。

### 9.4 Axios 返回结构

后端统一包了一层 `Result<T>`。前端在 Axios 响应拦截器中统一解包，Store 层直接拿业务数据。

### 9.5 启动方式

README 同时保留 `mvn spring-boot:run` 和 `java -jar` 两种方式。Windows 脚本只是帮助定位和执行命令，仍需要 JDK、Maven、Node.js，或项目内便携运行时。

## 10. 运行说明

- 默认使用 H2，MySQL 需要手动执行 `backend/src/main/resources/db/schema-mysql.sql`；如需演示数据，再执行 `backend/src/main/resources/db/demo-data-mysql.sql`。
- CSV 导出是当前页导出，不是 Excel，也不是全量任务导出。
- 公开仓库不应包含 `backend/target/`、`frontend/node_modules/`、`frontend/dist/`、`.idea/`、`.vscode/`、`*.log`、`.audit/`。

## 11. 后续可优化方向

1. 负责人选择目前基于演示账号，后续可扩展为完整用户管理。
2. 资讯刷新目前为手动触发，后续可考虑定时任务。
3. 当前没有 refresh token，后续可以补充更完整的登录续期方案。
4. 移动端只做了基础适配，后续可以针对小屏幕继续优化。

## 12. 验证方式

建议在修改后至少执行：

```bash
cd backend
mvn clean package -DskipTests
```

```bash
cd frontend
npm run build
```

也建议使用 `mentor / 123456` 和 `intern / 123456` 分别验证登录、任务列表、Dashboard、资讯关联权限和 CSV 导出。
