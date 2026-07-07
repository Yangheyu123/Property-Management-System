# 智慧物业管理系统

基于 Spring Boot + Vue 3 的智慧物业管理实训项目。系统覆盖系统管理、基础数据、物业服务、财务管理和数据看板，适合课程实训开发、联调和答辩演示。

## 技术栈

- 后端：Java 17、Spring Boot 3、Spring JDBC、H2、MySQL Driver、Maven
- 前端：Vue 3、Vite、Pinia、Vue Router、Element Plus、Axios、ECharts
- 数据库：默认 H2 内存库，可根据 `database/schema.sql` 和 `database/init_data.sql` 切换 MySQL

## 目录结构

```text
.
├── src/                    # Spring Boot 后端
├── frontend/               # Vue 3 前端
├── database/               # 建表和初始化脚本
├── docs/                   # 实训交付文档
├── scripts/                # 环境检查和启动脚本
├── pom.xml
├── README.md
└── 实训项目开发指导书.md
```

## 默认账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 系统管理员 | `admin` | `admin123` |
| 物业人员 | `property` | `123456` |
| 业主 | `owner` | `123456` |
| 财务专员 | `finance` | `123456` |
| 维修人员 | `repair` | `123456` |

## 测试数据

默认初始化数据已扩充，便于分页、筛选、统计和答辩演示：

- 5 个角色、7 个用户账号。
- 4 个小区、9 栋楼、20 套房屋。
- 15 个业主、15 条业主房屋关系。
- 12 条报修、10 条投诉建议。
- 6 个费用项目、18 条账单、9 条缴费记录。

## 后端启动

```bash
mvn spring-boot:run
```

后端地址：

- API：`http://localhost:8080/api/v1`
- H2 控制台：`http://localhost:8080/h2-console`
- H2 JDBC URL：`jdbc:h2:mem:spms`
- 用户名：`sa`
- 密码：空

## 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端地址：`http://localhost:5173`

也可以使用脚本启动：

```powershell
powershell -ExecutionPolicy Bypass -File scripts/check-env.ps1
powershell -ExecutionPolicy Bypass -File scripts/start-backend.ps1
powershell -ExecutionPolicy Bypass -File scripts/start-frontend.ps1
```

## 常用接口

| 功能 | 方法 | 地址 |
| --- | --- | --- |
| 登录 | POST | `/api/v1/auth/login` |
| 当前用户 | GET | `/api/v1/auth/me` |
| 数据看板 | GET | `/api/v1/dashboard` |
| 用户管理 | GET/POST/PUT/DELETE | `/api/v1/users` |
| 小区管理 | GET/POST/PUT/DELETE | `/api/v1/communities` |
| 报修管理 | GET/POST/PUT/DELETE | `/api/v1/repairs` |
| 报修流转 | PUT | `/api/v1/repairs/{id}/status` |
| 投诉回复 | PUT | `/api/v1/complaints/{id}/reply` |
| 账单缴费 | PUT | `/api/v1/bills/{id}/pay` |

## 已实现功能

- 登录认证和 Token 鉴权。
- 用户、角色、小区、楼栋、房屋、业主、业主房屋关联 CRUD。
- 报修、投诉、费用项目、账单、缴费记录 CRUD。
- 报修状态流转、投诉回复、账单缴费登记。
- 数据看板统计和图表展示。
- 统一响应格式、统一异常处理、跨域配置。
- H2 自动初始化数据，保留 MySQL 风格脚本。

## 跨设备迁移

项目已避免依赖本机绝对路径，并提供 `.gitattributes`、`.gitignore`、`package-lock.json`、`.env.example` 和 `frontend/.env.example`，用于稳定迁移和依赖复现。

迁移到同环境的新设备后：

1. 拷贝整个项目目录。
2. 不需要拷贝 `target/`、`frontend/node_modules/`、`frontend/dist/`、`.idea/`。
3. 执行 `scripts/check-env.ps1` 确认 Java 17、Maven、Node.js、npm 可用。
4. 执行 `scripts/start-backend.ps1` 和 `scripts/start-frontend.ps1`。

详细说明见 `docs/07_迁移运行说明.md`。

可覆盖的常用环境变量：

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `SERVER_PORT` | `8080` | 后端端口 |
| `DB_DRIVER` | `org.h2.Driver` | 数据库驱动 |
| `DB_URL` | H2 内存库 | 数据库连接 |
| `DB_USERNAME` | `sa` | 数据库用户名 |
| `DB_PASSWORD` | 空 | 数据库密码 |
| `SQL_INIT_MODE` | `always` | 是否自动初始化 SQL |
| `VITE_BACKEND_URL` | `http://localhost:8080` | 前端开发代理目标 |
| `VITE_DEV_PORT` | `5173` | 前端开发端口 |

## MySQL 切换说明

1. 创建数据库，例如 `spms`。
2. 执行 `database/schema.sql`。
3. 执行 `database/init_data.sql`。
4. 通过环境变量指定 MySQL 连接，并设置 `SQL_INIT_MODE=never`，避免启动时重复初始化。

## 前端设计说明

前端使用 Element Plus 作为后台管理系统的基础设计系统，并借鉴 `design-taste-frontend` 的质量检查原则：统一主题、清晰层级、单一强调色、稳定圆角、明确空状态、按钮和表单对比度可读。由于该 skill 明确不适用于密集后台管理系统，本项目没有使用营销页式大图排版，而是采用更适合实训管理台的高密度布局。

// [docs-readme] docs: 更新 README 项目交付与运行说明
