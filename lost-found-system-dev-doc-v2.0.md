# 校园失物招领管理系统 开发文档（v2.0 最终版）

## 1. 项目概述
### 1.1 项目背景
开发一个前后端分离的校园失物招领管理系统，解决传统线下信息分散、认领流程不规范的问题。

### 1.2 开发目标
- 实现用户发布失物/拾物信息、在线认领申请、管理员审核等核心业务
- 确保物品状态自动流转、过期自动下架
- 提供清晰的权限隔离和数据安全性

### 1.3 技术栈
- 前端：Vue3 + Vue Router + Pinia + Axios + Element Plus
- 后端：SpringBoot + MyBatis + MySQL 8.0
- 认证：JWT

---

## 2. 需求分析
### 2.1 角色定义
| 角色 | 权限描述 |
|------|----------|
| 普通用户（student） | 发布失物/拾物、申请认领、查看我的发布和认领进度 |
| 管理员（admin） | 审核认领、管理物品（强制下架）、用户管理、发布公告、管理类别 |

### 2.2 功能模块划分
1. **用户模块**：注册、登录、个人信息管理（仅限管理员可禁用用户）
2. **物品模块**：发布、列表查询（分页、分类、搜索）、详情、状态流转
3. **认领模块**：发起认领申请、管理员审核、进度查看
4. **公告模块**：管理员发布公告、首页展示
5. **系统管理模块**：用户管理、类别字典管理、定时任务（过期下架）

### 2.3 非功能需求
- 接口响应时间低于500ms（常规查询）
- 需进行基础输入校验（前端+后端双重校验）
- 所有涉及状态的更新操作须在事务内完成

---

## 3. 系统架构设计
### 3.1 总体架构图
```
[ 浏览器 ]  <--HTTP-->  [ Vue3 前端 ]  <--Axios/JSON-->  [ SpringBoot 后端 ]  <--MyBatis-->  [ MySQL 8.0 ]
```

### 3.2 后端分层结构
- **Controller**：接收请求，参数校验，调用Service，返回统一结果`Result`
- **Service/ServiceImpl**：业务逻辑处理
- **Mapper**：数据库操作（手写XML）
- **Entity**：实体类
- **Config**：配置类（跨域、JWT拦截器、定时任务）
- **Exception**：全局异常处理

### 3.3 前端目录结构
```
src/
├── api/          # 封装axios请求
├── assets/       # 静态资源
├── components/   # 公共组件
│   ├── AppLayout.vue      # 全局布局（顶栏导航+侧边栏+router-view）
│   ├── Pagination.vue     # 通用分页组件
│   └── ImageUpload.vue    # 图片上传组件
├── router/       # 路由配置+守卫
├── stores/       # Pinia状态管理
│   ├── user.js            # 用户状态（token/role/info）
│   └── category.js        # 类别字典缓存
├── utils/        # 工具函数（token处理等）
└── views/        # 页面级组件
    ├── Login.vue
    ├── Home.vue
    ├── NotFound.vue       # 404页面
    ├── item/
    │   ├── ItemList.vue
    │   ├── ItemDetail.vue
    │   ├── ItemPublish.vue
    │   └── MyItems.vue    # 我的发布
    ├── claim/
    │   ├── MyClaim.vue
    │   └── AdminClaim.vue
    ├── admin/
    │   ├── UserManage.vue
    │   ├── AnnounceManage.vue
    │   └── CategoryManage.vue
    └── ...
```

---

## 4. 数据库设计
### 4.1 ER图（简要文字描述）
- `user` 1 : N `item` （一个用户可发布多条物品）
- `item` 1 : N `claim_apply` （一个物品可能有多次认领申请）
- `user` 1 : N `claim_apply` （一个用户可申请多个物品）
- `user`（管理员） 1 : N `announcement`

### 4.2 表结构（共5张表）

**表1：user（用户表）**
| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | int | 主键自增 | 用户ID |
| username | varchar(50) | unique，非空 | 学号/工号 |
| password | varchar(255) | 非空 | BCrypt加密 |
| real_name | varchar(20) | 非空 | 真实姓名 |
| phone | varchar(11) | | 联系电话 |
| role | tinyint | 非空，默认0 | 0-普通用户，1-管理员 |
| status | tinyint | 非空，默认0 | 0-正常，1-禁用 |
| create_time | datetime | 非空 | 注册时间 |
| update_time | datetime | | 最后修改时间 |

**表2：item（物品表）**
| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | int | 主键自增 | 物品ID |
| user_id | int | 外键关联user.id | 发布者ID |
| type | tinyint | 非空 | 0-失物，1-拾物 |
| title | varchar(100) | 非空 | 物品名称 |
| category | varchar(20) | 非空 | 分类（如证件类、电子类） |
| lost_place | varchar(100) | | 丢失/捡拾地点 |
| description | text | | 详细描述 |
| image_url | varchar(255) | | 图片路径 |
| status | tinyint | 默认0 | 0-待认领，1-已认领，2-已过期 |
| create_time | datetime | 非空 | 发布时间 |
| expire_time | datetime | | 过期时间（后端自动计算create_time+30天） |

**表3：claim_apply（认领申请表）**
| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | int | 主键自增 | 申请ID |
| item_id | int | 外键关联item.id | 认领的物品ID |
| applicant_id | int | 外键关联user.id | 申请人ID |
| apply_desc | varchar(500) | 非空 | 证明描述 |
| status | tinyint | 默认0 | 0-待审核，1-通过，2-驳回 |
| audit_time | datetime | | 审核时间 |
| audit_admin_id | int | 外键关联user.id | 审核管理员ID |
| audit_comment | varchar(255) | | 审核意见 |
| create_time | datetime | 非空 | 申请时间 |

**表4：announcement（公告表）**
| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | int | 主键自增 | 公告ID |
| title | varchar(100) | 非空 | 公告标题 |
| content | text | | 公告内容 |
| create_admin_id | int | 外键关联user.id，NOT NULL | 发布人ID |
| create_time | datetime | 非空 | 发布时间 |
| status | tinyint | 非空，默认1 | 0-隐藏，1-展示（可随时切换） |
| update_time | datetime | | 最后修改时间 |

**表5：category_dict（类别字典表）**
| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | int | 主键自增 | |
| category_name | varchar(20) | 非空 | 类别名称 |
| sort_order | int | | 排序 |

> **注意**：`item.category` 存储的是 `varchar(20)` 文字值，与 `category_dict.category_name` 是**弱关联**（非外键约束，创建物品时从前端从字典表中拉取选择，但写入后不受字典变更影响）。若字典项被删除但已有物品引用该类别，物品仍保留原类别文字。

### 4.3 关键索引与约束
- user表：`username` 唯一索引
- item表：`user_id` 普通索引，联合索引 `(type, status)`
- claim_apply表：`UNIQUE(item_id, applicant_id)` 防止重复申请；`item_id` 普通索引；`applicant_id` 普通索引
- announcement表：`create_time` 普通索引（倒序查询优化）
- 所有外键均设置逻辑外键关联

---

## 5. RESTful API 接口设计
基础路径：`http://localhost:8080/api`

### 5.0 统一响应格式
普通响应：
```json
{
  "code": 200,
  "message": "success",
  "data": { }
}
```
分页响应：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 50,
    "records": [...]
  }
}
```

### 5.1 用户模块
| 方法 | 路径 | 说明 | 请求体/参数 | 响应 | 备注 |
|------|------|------|------------|------|------|
| POST | /user/register | 注册 | `{username, password, realName, phone}` | `Result` | 密码BCrypt加密 |
| POST | /user/login | 登录 | `{username, password}` | `{token, role}` | 需校验用户status是否为正常 |
| GET | /user/info | 获取个人信息 | Header: token | `User`实体（脱敏） | |
| PUT | /user/info | 修改手机号等 | `{phone}` | `Result` | |
| PUT | /user/password | 修改密码 | `{oldPassword, newPassword}` | `Result` | 须验证旧密码正确性 |
| GET | /user/{id} | 管理员查看用户详情 | 无 | `User`实体（脱敏） | 仅管理员，不可查看密码 |

> **注册安全说明**：为防止恶意批量注册，生产环境建议接入图形验证码；密码须满足长度≥6位。课程演示阶段可暂不接入验证码，但须保留扩展点。

### 5.2 物品模块
| 方法 | 路径 | 说明 | 请求体/参数 | 备注 |
|------|------|------|------------|------|
| POST | /item | 发布物品 | `{type, title, category, lostPlace, description, imageUrl}` | 调用重复校验（见6.1）；后端自动生成expire_time |
| GET | /item | 物品列表 | `?page=1&size=10&type=0&category=电子&keyword=手机` | **手写XML动态SQL**，LEFT JOIN user获取发布者姓名，不返回手机号 |
| GET | /item/{id} | 物品详情 | 无 | 返回物品+发布者信息，管理员或本人可见手机号 |
| GET | /item/my | 我的发布列表 | `?page=1&size=10&status=` | 仅查看本人发布的物品 |
| PUT | /item/{id} | 编辑物品（本人+待认领） | `{title, category, lostPlace, description, imageUrl}` | 仅限本人且status=0时编辑 |
| PUT | /item/{id}/status | 修改物品状态（管理员） | `{status}` | 仅管理员，且需校验前置状态合法性 |
| DELETE | /item/{id} | 删除自己发布的物品 | 无 | 仅本人且物品状态为“待认领”时可删（逻辑删除或物理删除均可，建议物理删除） |
| POST | /upload/image | 上传物品图片 | `multipart/form-data` | 返回图片URL；限制格式jpg/png/gif，大小≤5MB |

### 5.3 认领模块
| 方法 | 路径 | 说明 | 请求体/参数 | 备注 |
|------|------|------|------------|------|
| POST | /claim | 发起认领申请 | `{itemId, applyDesc}` | 校验：物品状态为0、非本人发布、无重复申请 |
| GET | /claim/my | 我的认领申请列表 | 无 | 关联物品标题返回 |
| GET | /claim/admin | 管理员查看待审核列表 | `?status=0&page=1` | **手写XML**关联用户和物品信息 |
| PUT | /claim/{id}/audit | 审核认领 | `{status, auditComment}` | 事务：同时更新申请和物品状态（通过时） |

### 5.4 公告模块
| 方法 | 路径 | 说明 | 请求体/参数 | 备注 |
|------|------|------|------------|------|
| GET | /announcement | 公告列表 | `?page=1&size=5` | 按时间倒序，仅返回status=1（展示中） |
| GET | /announcement/{id} | 公告详情 | 无 | 登录即可 |
| POST | /announcement | 发布公告 | `{title, content}` | 管理员 |
| PUT | /announcement/{id} | 修改公告 | `{title, content, status}` | 管理员，status可控制显隐 |
| DELETE | /announcement/{id} | 删除公告 | 无 | 管理员 |

### 5.5 管理模块
| 方法 | 路径 | 说明 | 请求体/参数 | 备注 |
|------|------|------|------------|------|
| GET | /admin/users | 用户列表 | `?page=1&size=10&keyword=` | 管理员，**手写XML条件查询** |
| PUT | /admin/users/{id}/status | 禁用/启用用户 | `{status}` | 管理员 |
| GET | /category | 获取所有类别 | 无 | 登录即可，按sort_order排序 |
| POST | /category | 新增类别 | `{categoryName, sortOrder}` | 管理员，校验名称不重复 |
| DELETE | /category/{id} | 删除类别 | 无 | 管理员；若有物品引用此类别，物品仍保留原文字（弱关联） |
| GET | /home/stats | 首页统计数据 | 无 | 返回{totalItems, claimedCount, pendingCount} |

---

## 6. 核心业务设计（详细流程与SQL要求）

### 6.1 物品重复发布校验
- **时机**：发布物品时
- **逻辑**：匹配用户ID、物品类型、分类，标题使用**模糊匹配**（`LIKE CONCAT('%', #{title}, '%')`），时间窗口24小时。这样即使用户给相似物品起了略有不同的标题也能检测到。
- **SQL**：
```sql
SELECT COUNT(*) FROM item
WHERE user_id = #{userId}
  AND type = #{type}
  AND (title LIKE CONCAT('%', #{title}, '%') OR #{title} LIKE CONCAT('%', title, '%'))
  AND category = #{category}
  AND create_time > DATE_SUB(NOW(), INTERVAL 24 HOUR)
```
- **返回值**：count>0 则抛出业务异常”请勿重复发布相似物品”
- **说明**：双向模糊匹配避免”校园卡”和”校园卡（蓝色）”这种相似标题被漏检

### 6.2 认领申请与审核事务
- **申请**：
  0. 校验申请人不是物品发布者（否则拒绝：“无法认领自己发布的物品”）
  1. 检查物品是否存在且 `status=0`
  2. 检查 `claim_apply` 表中是否已存在相同 `(item_id, applicant_id)` 记录
  3. 插入申请记录
- **审核通过**：
  1. 更新 `claim_apply.status=1`, `audit_time=now()`, `audit_admin_id=?`, `audit_comment=?`
  2. 同步更新 `item.status=1`
  3. 以上两步需在同一事务中 (`@Transactional`)
- **审核驳回**：仅更新申请状态为2及驳回原因，不影响物品状态

### 6.3 边界场景处理
- **物品过期后的待审核申请**：定时任务将物品标记为过期（status=2）时，应同步将该物品下所有"待审核"（status=0）的申请自动更新为"驳回"（status=2），并设置 `audit_comment='物品已过期，自动驳回'`。此逻辑也需放在定时任务中事务执行。
- **认领通过后的其他申请**：管理员通过某条认领申请后（物品变为status=1），同一物品下其他"待审核"申请应自动驳回，`audit_comment='物品已被他人认领'`。此逻辑包含在审核事务中。
- **管理员自我保护**：管理员不能禁用自己的账号（`PUT /admin/users/{id}/status` 时校验 `id != 当前登录管理员ID`）。
- **认领申请超时提醒**：普通用户可在"我的认领"页面看到申请已提交的天数；若超过7天未审核，前端显示"超时待审"标签（仅前端展示提醒，不自动修改状态）。

### 6.4 物品状态自动流转规则
| 当前状态 | 触发事件 | 新状态 | 约束条件 |
|----------|--------|--------|----------|
| 待认领(0) | 管理员通过认领 | 已认领(1) | 必须存在通过的申请 |
| 待认领(0) | 发布超过30天 + 无成功认领 | 已过期(2) | 由定时任务处理 |
| 待认领(0) | 管理员手动下架 | 已过期(2) | 管理员权限 |

**前端按钮动态显隐规则**（物品详情页）：
- “申请认领”：仅当 status=0 且 当前用户不是发布者时显示
- “删除物品”：仅当 status=0 且 当前用户是发布者时显示
- “标记已过期”（管理员）：仅当 status=0 时显示
- 认领审核列表：每个申请的“通过/驳回”按钮仅当申请状态为“待审核”时显示

### 6.5 过期自动下架定时任务
- **Spring表达式**：`@Scheduled(cron = "0 0 2 * * ?")` 每天2点执行
- **更新SQL**：
```sql
UPDATE item SET status = 2
WHERE status = 0
  AND create_time < DATE_SUB(NOW(), INTERVAL 30 DAY)
```
- **启动类**需添加 `@EnableScheduling`

### 6.6 权限控制设计
- **后端**：JWT拦截器校验token，解析角色。管理员接口使用自定义注解 `@AdminRequired`，由拦截器判断。拦截器需排除 `/api/user/login`、`/api/user/register` 路径。
- **前端**：
  - **全局前置守卫** (`router.beforeEach`)：
    1. 从 localStorage 读取 token，若不存在且目标页非 `/login`，重定向至 `/login`
    2. 若 token 存在，Base64 解码 payload 获取 `role` 和 `exp`（过期时间）
    3. 若 token 已过期，清除 token 并跳转 `/login`
    4. 若目标路由 `meta.requiresAdmin` 为 true 且 role ≠ 'admin'，重定向至首页
  - **按钮权限**：通过 `v-if="userStore.role==='admin'"` 控制。
  - **Axios 响应拦截器**：收到 401 状态码时清除 token 并跳转 `/login`；收到 403 时提示"无权限"。

---

## 7. 前端核心页面与组件设计
### 7.1 路由设计
| 路径 | 组件 | meta | 权限 | 说明 |
|------|------|------|------|------|
| /login | Login | `{guest: true}` | 公开 | 登录注册（已登录用户自动跳转首页） |
| / | Home | `{}` | 登录 | 物品列表首页（含统计卡片） |
| /item/publish | ItemPublish | `{}` | 登录 | 发布物品 |
| /item/:id | ItemDetail | `{}` | 登录 | 物品详情+认领按钮 |
| /item/my | MyItems | `{}` | 登录 | 我发布的物品列表 |
| /claim/my | MyClaim | `{}` | 登录 | 我的认领进度 |
| /admin/claim | AdminClaim | `{requiresAdmin: true}` | 管理员 | 认领审核 |
| /admin/users | UserManage | `{requiresAdmin: true}` | 管理员 | 用户管理 |
| /admin/announcement | AnnounceManage | `{requiresAdmin: true}` | 管理员 | 公告管理 |
| /admin/category | CategoryManage | `{requiresAdmin: true}` | 管理员 | 类别管理 |
| /:pathMatch(.*)* | NotFound | `{}` | 公开 | 404页面 |

### 7.2 状态管理与API封装
- **Pinia Store**：
  - `useUserStore`：存储 `token`、`role`、基本信息（`username`/`realName`/`phone`），提供 `login()`、`logout()`、`fetchUserInfo()` 方法。token 持久化到 localStorage。
  - `useCategoryStore`：缓存类别字典列表，首页加载时调用一次 `fetchCategories()`，发布物品和筛选时直接使用缓存数据，避免重复请求。
- **Axios封装**：在 `utils/request.js` 中创建实例：
  - `baseURL: '/api'`
  - `timeout: 10000`
  - 请求拦截器：从 `useUserStore` 读取 token 添加到 `Authorization: Bearer <token>` 头
  - 响应拦截器：处理 401 跳转 `/login`、403 提示无权限、其他错误统一 toast 提示
  - 导出封装好的 `get/post/put/del` 方法，返回解包后的 `response.data`

### 7.3 全局布局组件 (AppLayout)
- **结构**：顶部导航栏（系统名称 + 用户信息 + 退出按钮） + 侧边菜单栏（根据角色动态显隐管理菜单项，管理员可见全部菜单）+ `<router-view />` 主体区域
- **角色菜单区分**：
  - 普通用户：首页、发布物品、我的发布、我的认领
  - 管理员：额外显示 认领审核、用户管理、公告管理、类别管理
- **自适应**：小屏幕下侧边栏可折叠为汉堡菜单（断点 ≤768px 时触发）

### 7.4 npm 依赖清单
| 包名 | 版本（建议） | 用途 |
|------|-------------|------|
| `vue` | ^3.4 | 核心框架 |
| `vue-router` | ^4.3 | 前端路由 |
| `pinia` | ^2.1 | 状态管理 |
| `axios` | ^1.7 | HTTP 客户端 |
| `element-plus` | ^2.7 | UI 组件库 |
| `@element-plus/icons-vue` | ^2.3 | Element Plus 图标集 |
| `dayjs` | ^1.11 | 日期格式化与计算（发布时间、过期倒计时） |

> `dayjs` 必装：列表中的"X天前"、详情页的过期时间、认领超时提醒等都需要。

### 7.5 公共组件接口规格

**Pagination.vue**
| 类型 | 名称 | 说明 |
|------|------|------|
| Props | `currentPage: Number` | 当前页码（默认1） |
| Props | `pageSize: Number` | 每页条数（默认10） |
| Props | `total: Number` | 总记录数 |
| Emits | `@change(page)` | 页码或每页条数变化时触发 |

**ImageUpload.vue**
| 类型 | 名称 | 说明 |
|------|------|------|
| Props | `modelValue: String` | 当前图片URL（v-model 绑定） |
| Props | `maxSize: Number` | 最大文件大小MB（默认5） |
| Emits | `@update:modelValue(url)` | 上传成功后返回URL |

**AppLayout.vue**
| 类型 | 名称 | 说明 |
|------|------|------|
| Slot | `default` | 页面主体（内部放 `<router-view />`） |
| 无 Props | — | 直接读取 `useUserStore` 获取用户信息 |

### 7.6 页面设计详规

---

#### 7.6.1 Login.vue — 登录/注册页
```
┌──────────────────────────────────────────┐
│          校园失物招领管理系统              │
│                                          │
│  ┌────────────────────────────────┐      │
│  │  [ 登录 ]  [ 注册 ]  (Tab切换)  │      │
│  │                                  │      │
│  │  登录模式:                        │      │
│  │  学号/工号  [_______________]    │      │
│  │  密码       [_______________]    │      │
│  │  [        登  录        ]       │      │
│  │                                  │      │
│  │  注册模式（额外字段）:             │      │
│  │  真实姓名   [_______________]    │      │
│  │  手机号     [_______________]    │      │
│  │  确认密码   [_______________]    │      │
│  │  [        注  册        ]       │      │
│  └────────────────────────────────┘      │
└──────────────────────────────────────────┘
```
- **数据来源**：`POST /user/login`、`POST /user/register`
- **关键元素**：Tab切换登录/注册模式、表单校验（§7.7 对照表）、登录成功后将 token+role 写入 `useUserStore` 并跳转首页
- **状态**：登录中按钮 loading；已登录用户访问此页自动跳转首页（`meta.guest` 守卫）
- **注册成功**：自动切换回登录 Tab，提示"注册成功，请登录"

---

#### 7.6.2 Home.vue — 首页（物品列表+统计）
```
┌──────────────────────────────────────────┐
│  ┌─────┐ ┌─────┐ ┌─────┐               │
│  │ 120 │ │ 45  │ │ 75  │  ← 统计卡片   │
│  │总物品│ │已认领│ │待认领│               │
│  └─────┘ └─────┘ └─────┘               │
│                                          │
│  搜索: [___________]  分类: [下拉▼]      │
│  类型: (●全部 ○失物 ○拾物)               │
│  [ 搜索 ]  [ 重置 ]                      │
│                                          │
│  ┌──────────────────────────────┐        │
│  │ 📷 校园卡 (失物/证件类)        │        │
│  │ 图书馆二楼 · 2026-06-20      │ ← 卡片 │
│  │ [待认领] 发布者: 张三          │   网格  │
│  ├──────────────────────────────┤        │
│  │ 📷 手机 (拾物/电子类)          │        │
│  │ 食堂门口 · 2026-06-19         │        │
│  │ [待认领] 发布者: 李四          │        │
│  └──────────────────────────────┘        │
│         ◀ 1 2 3 ... 5 ▶                │
└──────────────────────────────────────────┘
```
- **数据来源**：`GET /home/stats`（统计卡片）、`GET /item?page=&type=&category=&keyword=`（列表，手写XML动态SQL）
- **关键元素**：3个统计卡片（`el-statistic` 或 `el-card`）、搜索栏（`el-input` + `el-select` 分类下拉 + `el-radio-group` 类型筛选）、物品卡片网格（`el-card` 内图片+标题+分类+地点+时间+状态标签+发布者）、分页器
- **状态标签颜色**：待认领=`type="primary"`（蓝）、已认领=`type="success"`（绿）、已过期=`type="info"`（灰）
- **分类下拉**：数据来自 `useCategoryStore` 缓存
- **点击卡片**：跳转 `/item/:id`

---

#### 7.6.3 ItemPublish.vue — 发布物品
```
┌──────────────────────────────────────────┐
│  发布失物 / 拾物信息                      │
│                                          │
│  类型:     ● 失物  ○ 拾物 (Radio)        │
│  物品名称: [________________] (≤100字符)  │
│  分类:     [请选择分类 ▼]                 │
│  丢失/捡拾地点: [________________]        │
│  详细描述: [________________]             │
│            [________________] (Textarea)  │
│            [________________]             │
│  上传图片: [ 📷 点击上传 ] (可选)          │
│            [预览图区域]                    │
│                                          │
│  [ 确认发布 ]  [ 取消 ]                   │
└──────────────────────────────────────────┘
```
- **数据来源**：`POST /upload/image`（图片）、`POST /item`（发布，含 §6.1 重复校验）
- **关键元素**：`el-form` + 各字段的 `el-form-item`、`el-radio-group`（类型）、`el-select`（分类，数据来自 `useCategoryStore`）、`el-input type="textarea"`（描述，4行）、`ImageUpload` 组件（可选）、提交按钮 loading + 重复发布 toast 提示
- **提交成功**：跳转至刚创建的物品详情页 `/item/:id`

---

#### 7.6.4 ItemDetail.vue — 物品详情
```
┌──────────────────────────────────────────┐
│  ← 返回列表                              │
│                                          │
│  ┌──────────┐                            │
│  │          │  物品名称: 校园卡            │
│  │  物品    │  类    型: 失物 [待认领]     │
│  │  图片    │  分    类: 证件类            │
│  │          │  地    点: 图书馆二楼         │
│  └──────────┘  发布时间: 2026-06-20      │
│                发布者:   张三              │
│                联系方式: 138****1234      │
│                详细描述:                  │
│                蓝色校园卡，上有照片...       │
│                                          │
│  [ 申请认领 ]  [ 编辑 ]  [ 删除 ]  [ 标记已过期 ] │
│   ↑普通用户    ↑本人   ↑本人    ↑仅管理员       │
│   status=0    status=0 status=0  status=0      │
│   非发布者                            │
└──────────────────────────────────────────┘
```
- **数据来源**：`GET /item/{id}`
- **按钮显隐**：严格按 §6.4 规则 — 每种按钮只在特定条件下渲染（`v-if`）
- **编辑**：点击后在当前页展开编辑表单（或弹窗），修改 `title/category/lostPlace/description/imageUrl`，调用 `PUT /item/{id}`
- **申请认领**：点击弹出 `el-dialog`，填写 `applyDesc`（1-500字），提交 `POST /claim`
- **联系方式**：仅管理员或物品发布者本人可见完整手机号，其他用户显示脱敏

---

#### 7.6.5 MyItems.vue — 我的发布列表
```
┌──────────────────────────────────────────┐
│  我的发布                                 │
│                                          │
│  状态筛选: (●全部 ○待认领 ○已认领 ○已过期) │
│                                          │
│  ┌──────────────────────────────────────┐│
│  │ # │ 标题  │ 类型 │ 状态  │ 时间  │操作││
│  ├───┼───────┼──────┼───────┼───────┼───┤│
│  │ 1 │校园卡 │ 失物 │待认领 │06-20 │编辑││
│  │   │       │      │       │      │删除││
│  │ 2 │手机   │ 拾物 │已认领 │06-15 │ — ││
│  └──────────────────────────────────────┘│
│         ◀ 1 2 3 ▶                       │
└──────────────────────────────────────────┘
```
- **数据来源**：`GET /item/my?page=&size=&status=`
- **关键元素**：`el-radio-group` 状态筛选、`el-table` 数据表格（标题列可点击跳详情）、状态标签、操作列（编辑/删除仅 status=0 时显示）

---

#### 7.6.6 MyClaim.vue — 我的认领进度
```
┌──────────────────────────────────────────┐
│  我的认领申请                             │
│                                          │
│  ┌──────────────────────────────────────┐│
│  │ # │ 物品标题 │ 状态   │ 申请时间│审核意见││
│  ├───┼─────────┼────────┼────────┼───────┤│
│  │ 1 │ 校园卡  │ 待审核 │ 06-20  │  —    ││
│  │   │         │[超时]  │(7天前) │       ││
│  │ 2 │ 钥匙    │ ✅通过 │ 06-18  │ 确认  ││
│  │ 3 │ U盘     │ ❌驳回 │ 06-15  │ 不符  ││
│  └──────────────────────────────────────┘│
│         ◀ 1 2 3 ▶                       │
└──────────────────────────────────────────┘
```
- **数据来源**：`GET /claim/my`
- **关键元素**：`el-table`（物品标题可点击跳物品详情）、状态标签（待审核=warning、通过=success、驳回=danger）、超时提醒（申请>7天 + status=0 → 显示橙色"超时待审"标签，用 `dayjs` 计算天数差）、审核意见列

---

#### 7.6.7 AdminClaim.vue — 认领审核（管理员）
```
┌──────────────────────────────────────────┐
│  认领审核管理                             │
│                                          │
│  状态筛选: (●待审核 ○已通过 ○已驳回)      │
│                                          │
│  ┌──────────────────────────────────────────────────────┐
│  │ # │ 物品  │ 申请人 │ 申请描述 │ 时间  │ 状态 │ 操作  ││
│  ├───┼──────┼────────┼─────────┼──────┼──────┼───────┤│
│  │ 1 │校园卡│ 李四   │ 我的卡..│06-20 │待审核│[通过] ││
│  │   │      │        │         │      │      │[驳回] ││
│  │ 2 │手机  │ 王五   │ 银色的..│06-19 │已通过│  —   ││
│  └──────────────────────────────────────────────────────┘│
│         ◀ 1 2 3 ▶                                      │
└──────────────────────────────────────────────────────────┘
```
- **数据来源**：`GET /claim/admin?status=&page=`
- **关键元素**：状态筛选 + `el-table`（手写XML关联查询 user + item）、通过/驳回按钮仅 `status=0` 时显示
- **审核操作**：点击通过/驳回 → `el-dialog` 弹出 → 填写 `auditComment` → 确认提交 `PUT /claim/{id}/audit` → 刷新列表
- **通过时后端事务**：同步更新 item.status=1 + 自动驳回其他申请（§6.3）

---

#### 7.6.8 UserManage.vue — 用户管理（管理员）
```
┌──────────────────────────────────────────┐
│  用户管理                                 │
│                                          │
│  搜索: [学号/姓名_______] [搜索]          │
│                                          │
│  ┌────────────────────────────────────────────────┐
│  │ # │ 学号  │ 姓名 │ 手机  │ 角色   │ 状态 │操作 ││
│  ├───┼──────┼──────┼──────┼───────┼──────┼─────┤│
│  │ 1 │202401│ 张三 │138.. │ 普通  │ 正常 │[禁用]││
│  │ 2 │admin │ 管理员│ —   │ 管理员│ 正常 │  —  ││
│  └────────────────────────────────────────────────┘│
│         ◀ 1 2 3 ▶                                │
└──────────────────────────────────────────────────┘
```
- **数据来源**：`GET /admin/users?page=&keyword=`（手写XML条件查询）
- **关键元素**：搜索框 + `el-table`、角色标签（管理员=warning 色）、状态标签（正常=success、禁用=danger）
- **禁用/启用**：当前登录管理员自己的行不显示操作按钮（§6.3 自我保护）；点击禁用/启用前 `el-message-box` 二次确认，调用 `PUT /admin/users/{id}/status`

---

#### 7.6.9 AnnounceManage.vue — 公告管理（管理员）
```
┌──────────────────────────────────────────┐
│  公告管理                    [+ 发布公告] │
│                                          │
│  ┌──────────────────────────────────────┐│
│  │ # │ 标题    │ 发布时间 │ 状态 │ 操作 ││
│  ├───┼────────┼─────────┼──────┼──────┤│
│  │ 1 │系统维护 │ 06-20   │ 展示 │[编辑]││
│  │   │        │         │      │[隐藏]││
│  │   │        │         │      │[删除]││
│  │ 2 │认领须知 │ 06-18   │ 隐藏 │[展示]││
│  └──────────────────────────────────────┘│
│         ◀ 1 2 3 ▶                       │
└──────────────────────────────────────────┘
```
- **数据来源**：`GET /announcement?page=`、`POST /announcement`、`PUT /announcement/{id}`、`DELETE /announcement/{id}`
- **关键元素**：`el-table` + 新增/编辑弹窗（`el-dialog` 内含 `el-form`，status 字段为 switch 开关控制显隐）、删除二次确认
- **首页公告**：Home 页调用 `GET /announcement?size=5`（仅返回 `status=1` 展示中的），在统计卡片下方用 `el-timeline` 展示

---

#### 7.6.10 CategoryManage.vue — 类别管理（管理员）
```
┌──────────────────────────────────────────┐
│  类别管理                    [+ 新增类别] │
│                                          │
│  ┌────────────────────────────────┐      │
│  │ # │ 类别名称 │ 排序 │ 操作     │      │
│  ├───┼─────────┼─────┼─────────┤      │
│  │ 1 │ 证件类  │  1  │[编辑]   │      │
│  │   │         │     │[删除]   │      │
│  │ 2 │ 电子类  │  2  │[编辑]   │      │
│  │ 3 │ 生活用品│  3  │[删除]   │      │
│  │ 4 │ 服饰类  │  4  │         │      │
│  │ 5 │ 其他    │  5  │         │      │
│  └────────────────────────────────┘      │
└──────────────────────────────────────────┘
```
- **数据来源**：`GET /category`、`POST /category`、`DELETE /category/{id}`
- **关键元素**：`el-table`（按 `sort_order` 升序）、新增/编辑弹窗、删除二次确认（提示弱关联说明）
- **新增/编辑**：校验名称不重复、sort_order 为数字

---

#### 7.6.11 NotFound.vue — 404页面
```
┌──────────────────────────────────────────┐
│                                          │
│              (⊙﹏⊙)                      │
│            页面未找到                     │
│            404                           │
│                                          │
│          [ 返回首页 ]                     │
│                                          │
└──────────────────────────────────────────┘
```
- **关键元素**：居中显示、`el-empty` 组件（或自定义插画）、"返回首页"按钮（`router.push('/')`）

---

### 7.7 表单校验规则 → 页面字段对照
| 页面 | 字段 | Element Plus 规则 | 触发时机 |
|------|------|------------------|---------|
| Login（注册） | username | `required`、`pattern: /^[a-zA-Z0-9]{5,20}$/`、"5-20位数字字母" | blur + submit |
| Login（注册） | password | `required`、`min:6`、"密码至少6位" | blur + submit |
| Login（注册） | confirmPassword | `required`、`validator: 与password一致` | blur + submit |
| Login（注册） | realName | `required`、`min:2, max:20` | blur + submit |
| Login（注册） | phone | `pattern: /^1\d{10}$/`、"请输入11位手机号" | blur + submit |
| Login（登录） | username | `required` | submit |
| Login（登录） | password | `required` | submit |
| ItemPublish | title | `required`、`min:1, max:100` | blur + submit |
| ItemPublish | category | `required`、`type: 'enum'`（下拉必选） | change + submit |
| ItemPublish | type | `required` | change |
| ItemDetail（认领弹窗） | applyDesc | `required`、`min:1, max:500` | blur + submit |
| AnnounceManage | title | `required`、`min:1, max:100` | blur + submit |
| CategoryManage | categoryName | `required`、`max:20` | blur + submit |
| UserManage（修改密码） | oldPassword | `required` | blur + submit |
| UserManage（修改密码） | newPassword | `required`、`min:6` | blur + submit |

### 7.8 核心交互流程（前端视角）

**流程1：用户登录**
```
进入 /login → 已登录? → 是 → 跳转首页
                      → 否 → 输入学号+密码 → 点击登录
                           → POST /user/login
                           → 成功: store.setToken(resp.token), store.setRole(resp.role)
                                   → router.push('/')
                           → 失败: ElMessage.error(resp.message)
```

**流程2：发布物品**
```
进入 /item/publish（需登录）
  → 填写表单 → 前端校验 → 上传图片(可选, POST /upload/image) 
  → 获得 imageUrl → 点击"确认发布"
  → POST /item → 成功: 跳转 /item/:新ID
              → 重复: ElMessage.warning("请勿重复发布相似物品")
```

**流程3：申请认领**
```
物品详情页 /item/:id
  → 用户点击"申请认领"（仅 status=0 且非发布者）
  → 弹出 el-dialog → 填写 applyDesc → 提交 POST /claim
  → 成功: ElMessage.success + 关闭弹窗
  → 失败: ElMessage.error（"已申请过"/"无法认领自己发布的物品"/"物品状态异常"）
```

**流程4：管理员审核**
```
/admin/claim → 筛选"待审核"
  → 点击[通过] → 弹窗填 auditComment → 确认
  → PUT /claim/{id}/audit {status:1, auditComment}
  → 后端事务: 更新申请+更新物品+自动驳回其他 → 刷新列表
  → 点击[驳回] → 同上, status:2，不影响物品状态
```

**流程5：过期自动处理（前端无感知）**
```
后端定时任务每天2:00执行 →
  SQL: UPDATE item SET status=2 WHERE status=0 AND create_time < 30天前
  SQL: UPDATE claim_apply SET status=2, audit_comment='物品已过期，自动驳回'
       WHERE status=0 AND item_id IN (上述过期物品)
  → 用户再次访问页面时自然看到 status 已变更
```

### 7.9 视觉主题规范
| 项目 | 值 | 说明 |
|------|-----|------|
| 主色 | `#409EFF`（Element Plus 默认蓝） | 按钮、链接、选中态 |
| 成功色 | `#67C23A` | 已认领标签、通过状态 |
| 警告色 | `#E6A23C` | 待审核标签、超时提醒 |
| 危险色 | `#F56C6C` | 驳回标签、删除按钮 |
| 信息色 | `#909399` | 已过期标签 |
| 页面背景 | `#F2F3F5` | 浅灰背景 |
| 卡片背景 | `#FFFFFF` | 白色卡片 + 轻微阴影 |
| 字体大小 | 标题 20px / 正文 14px / 辅助 12px |
| 圆角 | 卡片 8px / 按钮 4px |
| 响应式断点 | 768px — 低于此宽度侧边栏折叠为汉堡菜单，表格改为卡片布局 |

---

## 8. 安全性设计
### 8.1 密码安全
- 密码须满足最小长度 **6 位**（前端校验 + 后端 `@Length(min=6)` 校验）
- 后端使用 **BCrypt** 加密存储（`spring-security-crypto` 的 `BCryptPasswordEncoder`），不可明文或可逆加密
- 修改密码接口须验证旧密码正确性

### 8.2 SQL注入防护
- 所有动态SQL中用户输入参数**必须使用 `#{}` 占位符**（MyBatis预编译），**禁止使用 `${}`** 拼接用户输入
- `LIKE` 查询使用 `CONCAT('%', #{keyword}, '%')` 模式，不要手动拼接 `%`

### 8.3 CORS跨域配置
- 后端 `CorsConfig` 实现 `WebMvcConfigurer.addCorsMappings`：
  - 开发环境允许 `http://localhost:5173`（Vite默认端口）
  - 允许的方法：`GET, POST, PUT, DELETE, OPTIONS`
  - 允许的头部：`Content-Type, Authorization`
  - 允许携带凭证：`Access-Control-Allow-Credentials: true`
- 前端 `vite.config.js` 配置代理：`/api` → `http://localhost:8080/api`（开发阶段使用，生产环境由 Nginx 反向代理）

### 8.4 JWT安全
- JWT 密钥存储在 `application.yml` 中，使用足够长度的随机字符串（≥256位）
- Token 有效期建议设置为 **24小时**
- 生产环境须将密钥放在环境变量中，不可写入代码仓库

---

## 9. 异常处理与验证规则
### 9.1 后端全局异常处理
- 自定义业务异常类 `BusinessException(code, message)`
- `@RestControllerAdvice` 捕获异常并返回 `Result.error`

### 9.2 重要验证规则（前后端均需实现）
- 学号/工号：长度5-20位数字字母组合
- 手机号：11位数字
- 物品标题：1-100字符
- 认领描述：1-500字符
- 所有分页参数最小值为1

---

## 10. 部署方案

### 10.1 推荐架构
```
[ 用户浏览器 ]
      │
      ▼
[ Nginx :80 ]  ── 静态资源 (Vue3 dist/)  ── /api/* 反向代理 ──▶  [ SpringBoot :8080 ]
                                                                        │
                                                                        ▼
                                                                  [ MySQL :3306 ]
```

### 10.2 前端部署
```bash
# 构建
npm run build                          # 输出到 dist/ 目录

# Nginx 关键配置
server {
    listen       80;
    server_name  localhost;
    root         /usr/share/nginx/html;  # dist/ 内容复制到此
    index        index.html;

    # Vue Router history 模式回退
    location / {
        try_files $uri $uri/ /index.html;
    }

    # API 反向代理
    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### 10.3 后端部署
```bash
# Maven 打包
mvn clean package -DskipTests       # 输出 target/lost-found-0.0.1.jar

# 运行（指定环境）
java -jar lost-found-0.0.1.jar --spring.profiles.active=prod
```

### 10.4 数据库部署
```sql
-- 1. 创建数据库（UTF-8 字符集）
CREATE DATABASE lost_found DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 2. 执行建表脚本 schema.sql（包含所有5张表、索引、初始管理员账号）
--    source schema.sql;

-- 3. 初始管理员账号
--    username: admin
--    password: admin123（BCrypt加密后写入，首次登录后应修改）
```

### 10.5 环境变量（生产环境）
| 变量 | 说明 | 示例 |
|------|------|------|
| `DB_HOST` | 数据库地址 | `127.0.0.1` |
| `DB_PORT` | 数据库端口 | `3306` |
| `DB_NAME` | 数据库名 | `lost_found` |
| `DB_USER` | 数据库用户 | `root` |
| `DB_PASS` | 数据库密码 | `***` |
| `JWT_SECRET` | JWT签名密钥 | 随机256位字符串 |
| `UPLOAD_PATH` | 图片上传目录 | `/data/uploads/` |

---

## 11. 开发里程碑建议
1. 搭建前后端项目骨架，建表，配置 MyBatis，实现登录注册（含 BCrypt + JWT）
2. 完成物品 CRUD（发布、列表/分页/筛选、详情、编辑、删除、重复校验、图片上传）
3. 实现认领申请和审核（核心事务 + 自动驳回其他申请 + 管理员自我保护）
4. 加入管理员功能（用户管理、公告管理含显隐切换、类别管理、强制下架）
5. 添加定时任务（过期下架 + 自动驳回待审核申请）、前端路由守卫、按钮权限、Layout 布局
6. 联调、测试全部接口、部署上线、编写部署文档和课程报告

---

## 12. 最终完备性确认
经过多轮审查与整合，本开发文档覆盖任务书全部要求，字段对齐、业务完整、权限清晰。已补充缺失的接口（图片上传、物品编辑、公告修改、密码修改、首页统计等）、完善边界场景处理（过期自动驳回、认领冲突处理）、新增安全性设计章节和部署方案。**可直接用于编码实现。**

---

## 13. 逐步开发任务拆分

每个任务独立可验证，依赖关系用 `→` 标注。按顺序执行，完成一个再开始下一个。

### 阶段一：项目骨架（零依赖，可并行）

| 任务 | 产出文件 | 验证方式 |
|------|---------|---------|
| **T1.1** 创建后端 SpringBoot 项目 | `pom.xml`、`Application.java`、`application.yml`、`application-dev.yml` | `mvn spring-boot:run` 启动成功 |
| **T1.2** 创建数据库 + 建表 | `schema.sql`（5张表、索引、初始数据） | MySQL 执行后 `SHOW TABLES` 验证 |
| **T1.3** 创建前端 Vite+Vue3 项目 | `package.json`、`vite.config.js`、`index.html`、`main.js`、`App.vue` | `npm run dev` 打开看到空白页 |

### 阶段二：后端基础设施（依赖 T1.1）

| 任务 | 产出文件 | 验证方式 |
|------|---------|---------|
| **T2.1** 统一响应 + 全局异常 | `common/Result.java`、`common/PageResult.java`、`exception/BusinessException.java`、`exception/GlobalExceptionHandler.java` | 编译通过 |
| **T2.2** 实体类 (5张表) | `entity/User.java`、`entity/Item.java`、`entity/ClaimApply.java`、`entity/Announcement.java`、`entity/CategoryDict.java` | 编译通过 |
| **T2.3** JWT 工具 + 拦截器 | `utils/JwtUtil.java`、`config/JwtInterceptor.java`、`config/WebMvcConfig.java`、`annotation/AdminRequired.java` | 编译通过 |
| **T2.4** CORS + 基础配置 | `config/CorsConfig.java`（合并到 WebMvcConfig） | 编译通过 |

### 阶段三：用户模块（端到端，依赖 T2 + T1.3）

| 任务 | 产出文件 | 验证方式 |
|------|---------|---------|
| **T3.1** 后端-用户 Mapper+XML | `mapper/UserMapper.java` + `resources/mapper/UserMapper.xml`（含条件查询） | — |
| **T3.2** 后端-用户 Service | `service/UserService.java` + `service/impl/UserServiceImpl.java`（BCrypt 加密 + 登录返回 JWT） | — |
| **T3.3** 后端-用户 Controller | `controller/UserController.java`（register/login/info/password/getUserById） | **Postman 测试全部 6 个接口** |
| **T3.4** 前端-Axios 封装 | `utils/request.js`（拦截器+token+401/403 处理） | — |
| **T3.5** 前端-用户 Store | `stores/user.js`（token/role/info + login/logout/fetchUserInfo） | — |
| **T3.6** 前端-路由骨架 | `router/index.js`（全部 11 条路由 + 全局前置守卫） | — |
| **T3.7** 前端-Login 页面 | `views/Login.vue`（登录+注册 Tab 切换 + 表单校验） | **浏览器注册→登录→跳转首页** |

### 阶段四：物品模块（依赖 T3）

| 任务 | 产出文件 | 验证方式 |
|------|---------|---------|
| **T4.1** 后端-物品 Mapper+XML | `mapper/ItemMapper.java` + `resources/mapper/ItemMapper.xml`（动态 SQL：分页+筛选+LEFT JOIN user） | — |
| **T4.2** 后端-物品 Service | `service/ItemService.java` + `service/impl/ItemServiceImpl.java`（重复校验 + expire_time 自动计算） | — |
| **T4.3** 后端-物品 Controller | `controller/ItemController.java`（create/list/detail/myItems/update/delete/updateStatus） | **Postman 测试全部 7 个接口** |
| **T4.4** 后端-图片上传 | `controller/UploadController.java`（multipart 接收 + 限格式限大小） | Postman 上传图片返回 URL |
| **T4.5** 前端-AppLayout 布局 | `components/AppLayout.vue`（顶栏+侧栏+角色菜单+折叠） | 登录后看到完整布局 |
| **T4.6** 前端-分类 Store | `stores/category.js`（fetchCategories 缓存） | — |
| **T4.7** 前端-公共组件 | `components/Pagination.vue`、`components/ImageUpload.vue` | — |
| **T4.8** 前端-Home 首页 | `views/Home.vue`（统计卡片+搜索栏+物品卡片网格+分页） | **浏览器：搜索筛选翻页正常** |
| **T4.9** 前端-发布页 | `views/item/ItemPublish.vue`（表单+图片上传+重复校验提示） | 发布物品→跳转详情 |
| **T4.10** 前端-详情页 | `views/item/ItemDetail.vue`（信息展示+按钮显隐+认领弹窗+编辑功能） | 详情展示正常 |
| **T4.11** 前端-我的发布 | `views/item/MyItems.vue`（状态筛选+表格+编辑/删除） | 我的发布列表正常 |

### 阶段五：认领模块（依赖 T4）

| 任务 | 产出文件 | 验证方式 |
|------|---------|---------|
| **T5.1** 后端-认领 Mapper+XML | `mapper/ClaimApplyMapper.java` + `resources/mapper/ClaimApplyMapper.xml`（关联查询） | — |
| **T5.2** 后端-认领 Service | `service/ClaimApplyService.java` + `service/impl/ClaimApplyServiceImpl.java`（事务：申请校验+审核+自动驳回冲突申请） | — |
| **T5.3** 后端-认领 Controller | `controller/ClaimApplyController.java`（create/myList/adminList/audit） | **Postman 测试全部 4 个接口+事务验证** |
| **T5.4** 前端-我的认领 | `views/claim/MyClaim.vue`（状态标签+超时提醒） | 认领列表展示正常 |
| **T5.5** 前端-审核管理 | `views/claim/AdminClaim.vue`（状态筛选+通过/驳回弹窗） | 审核操作正常 |

### 阶段六：管理模块（依赖 T5）

| 任务 | 产出文件 | 验证方式 |
|------|---------|---------|
| **T6.1** 后端-公告 CRUD | `mapper/AnnouncementMapper.java` + XML + Service + `controller/AnnouncementController.java` | Postman 测试 5 个接口 |
| **T6.2** 后端-用户管理 | `controller/AdminController.java`（userList + updateUserStatus，含自我保护） | Postman 测试 |
| **T6.3** 后端-类别管理 | `mapper/CategoryDictMapper.java` + Service + `controller/CategoryController.java` | Postman 测试 3 个接口 |
| **T6.4** 后端-首页统计 | 在 `ItemController` 或 `HomeController` 增加 `/home/stats` | Postman 验证数据 |
| **T6.5** 前端-用户管理页 | `views/admin/UserManage.vue`（搜索+表格+禁用/启用+自我保护） | 页面正常 |
| **T6.6** 前端-公告管理页 | `views/admin/AnnounceManage.vue`（表格+新增/编辑弹窗+显隐开关+删除） | 页面正常 |
| **T6.7** 前端-类别管理页 | `views/admin/CategoryManage.vue`（表格+新增/编辑弹窗+删除确认） | 页面正常 |
| **T6.8** 前端-404页面 | `views/NotFound.vue` | 访问不存在路由显示 404 |

### 阶段七：收尾（依赖 T6）

| 任务 | 产出文件 | 验证方式 |
|------|---------|---------|
| **T7.1** 后端-定时任务 | `task/ItemExpireTask.java`（过期物品+自动驳回待审核申请，事务） | 修改数据库时间后手动触发验证 |
| **T7.2** 后端-启动类补全 | `Application.java` 添加 `@EnableScheduling`、`@MapperScan`、`@Transactional` | 启动无报错 |
| **T7.3** 前端-首页嵌入公告 | Home.vue 添加公告时间线（`GET /announcement`，仅展示中） | 首页看到公告 |
| **T7.4** 前端-修改密码入口 | AppLayout 用户下拉菜单增加"修改密码"弹窗 | 修改密码正常 |
| **T7.5** 联调测试 | 全流程走通：注册→登录→发布→认领→审核→过期 | 无报错 |

---

### 依赖关系图

```
阶段一 (并行)
  T1.1 ← 后端项目 ────────────────┐
  T1.2 ← 数据库                   │
  T1.3 ← 前端项目 ────────────┐   │
                              │   │
阶段二 (依赖 T1.1)             │   │
  T2.1 → T2.2 → T2.3 → T2.4  │   │
                              │   │
阶段三 (依赖 T2 + T1.3)        │   │
  T3.1 → T3.2 → T3.3 ────────┤   │
  T3.4 → T3.5 → T3.6 → T3.7 ─┘   │
       ↑──────────────────────────┘
阶段四 (依赖 T3)
  T4.1 → T4.2 → T4.3 → T4.4
  T4.5 → T4.6 → T4.7
  T4.8 (需 T4.3 + T4.5 + T4.6 + T4.7)
  T4.9 → T4.10 → T4.11

阶段五 (依赖 T4)
  T5.1 → T5.2 → T5.3
  T5.4 → T5.5

阶段六 (依赖 T5)
  T6.1 T6.2 T6.3 T6.4 (4个后端任务可并行)
  T6.5 T6.6 T6.7 T6.8 (前端按后端接口逐个对接)

阶段七 (依赖 T6)
  T7.1 → T7.2 → T7.3 → T7.4 → T7.5
```

### 执行约定

- 每个任务执行前，先告诉我"开始 Txx"，我会列出该任务涉及的所有文件内容
- 每个任务完成后，按验证方式确认通过，再进入下一个
- 遇到文档未覆盖的细节（如具体异常文案、前端 loading 状态等），由我自行补全合理实现