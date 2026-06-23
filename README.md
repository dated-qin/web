# 校园失物招领管理系统

基于 Vue 3 + Spring Boot 的校园失物招领管理平台，支持失物/拾物发布、认领申请审核、公告管理等功能。

## 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | Vue 3 + Vite + Element Plus + Pinia + Axios |
| 后端 | Spring Boot 3.3 + MyBatis + MySQL |
| 认证 | JWT 拦截器 |
| 构建 | Maven (后端) / Vite (前端) |

## 功能模块

- **用户模块** — 注册/登录、个人信息修改、密码修改、角色管理（普通用户/管理员）
- **物品模块** — 失物/拾物发布、列表搜索、详情查看、图片上传、30 天自动过期
- **认领模块** — 认领申请提交、管理员审核（通过/驳回）、事务内自动驳回其他申请
- **公告模块** — 公告发布/编辑/隐藏、首页展示
- **类别管理** — 物品分类字典维护、排序
- **用户管理（管理员）** — 用户列表、启用/禁用

## 项目结构

```
web/
├── frontend/                # Vue 3 前端
│   ├── src/
│   │   ├── api/             # Axios 接口封装
│   │   ├── components/      # 公共组件 (AppLayout, Pagination, ImageUpload)
│   │   ├── router/          # Vue Router 路由
│   │   ├── stores/          # Pinia 状态管理
│   │   ├── utils/           # 工具函数 (request 拦截器)
│   │   └── views/           # 页面
│   │       ├── admin/       # 后台管理（用户/公告/类别）
│   │       ├── claim/       # 认领（我的申请/审核）
│   │       └── item/        # 物品（发布/详情/我的物品）
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
├── backend/                 # Spring Boot 后端
│   └── src/main/
│       ├── java/com/lostfound/
│       │   ├── annotation/  # 自定义注解 (@AdminRequired)
│       │   ├── common/      # 统一响应 (Result, PageResult)
│       │   ├── config/      # WebMvc 配置 & JWT 拦截器
│       │   ├── controller/  # 控制器
│       │   ├── dto/         # 数据传输对象
│       │   ├── entity/      # 实体类
│       │   ├── exception/   # 全局异常处理
│       │   ├── mapper/      # MyBatis Mapper
│       │   ├── service/     # 业务逻辑
│       │   ├── task/        # 定时任务（物品过期）
│       │   └── utils/       # JWT 工具类
│       └── resources/
│           ├── schema.sql   # 数据库初始化脚本
│           └── application.yml
└── README.md
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- Node.js 18+
- MySQL 8.0+

### 1. 数据库初始化

执行 `backend/src/main/resources/schema.sql` 建表并导入初始数据：

- 默认管理员账号：`admin` / `admin123`
- 预设物品分类：证件类、电子类、生活用品、服饰类、其他

### 2. 后端启动

```bash
cd backend
# 修改 application.yml 中的数据库连接信息
mvn spring-boot:run
```

服务默认运行在 `http://localhost:8080`。

### 3. 前端启动

```bash
cd frontend
npm install
npm run dev
```

开发服务器默认运行在 `http://localhost:5173`，代理请求到后端。

### 4. 访问系统

| 角色 | 账号 | 密码 |
|------|------|------|
| 管理员 | admin | admin123 |
| 普通用户 | 自行注册 | — |

## 核心业务流程

### 认领审核流程

```
用户发布物品 → 其他用户申请认领 → 管理员审核
                                      ├─ 通过 → 物品标记"已认领" + 自动驳回该物品其他申请（同一事务）
                                      └─ 驳回 → 仅该申请被驳回，物品保持"待认领"
```

关键约束：
- 发布者不能认领自己的物品
- 同一用户不能重复申请同一物品
- 已认领/已过期的物品不可申请
- 审核通过时，物品状态变更与其他申请驳回在同一数据库事务中执行，保证数据一致性

### 物品过期机制

物品发布 30 天后自动标记为"已过期"，由后端定时任务 `ItemExpireTask` 定期扫描处理。

## 相关文档

- [验收清单](acceptance-checklist.md)
- [开发文档](lost-found-system-dev-doc-v2.0.md)
