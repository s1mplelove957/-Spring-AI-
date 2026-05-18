# 智慧图书馆综合服务平台

基于 Spring AI + DeepSeek 的企业级智慧图书馆综合服务平台，包含读者服务门户(C端)、核心借还业务流、AI 智慧中台、阅读社区、馆务运营大后台(B端)及数据分析支撑。

## 环境依赖

- **JDK 17+** (后端运行)
- **Node.js 18+** (前端构建)
- **MySQL 8.0+** (数据库)
- **Redis** (缓存 & Session)
- **Maven 3.8+** (后端构建)

## 快速启动

### 1. 数据库初始化

```sql
-- 执行 schema.sql 创建数据库和表
source server/src/main/resources/schema.sql;

-- 执行 data.sql 初始化字典数据
source server/src/main/resources/data.sql;
```

### 2. 启动后端

```bash
cd server
mvn spring-boot:run
```

后端默认运行在 `http://localhost:8080`

### 3. 启动前端

```bash
cd web
npm install
npm run dev
```

前端默认运行在 `http://localhost:5173`

## 默认账号密码

系统首次启动时会自动初始化以下账号（明文密码，不加密）：

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 超级管理员 | admin | admin123 | 拥有所有权限 |
| 普通读者 | reader | reader123 | 普通读者角色 |
| 采编馆员 | cataloger | cataloger123 | 图书采编管理 |
| 流通馆员 | circulation | circulation123 | 借还书管理 |

> **注意**：所有账号密码按项目要求以明文存储，仅用于开发测试环境。

## 项目结构

```
ZhiHuiTuShu/
├── server/                          # 后端 Spring Boot 工程
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/library/
│       │   ├── LibraryApplication.java
│       │   ├── config/              # 配置类 (WebConfig, MyBatisPlusConfig, RedisConfig, DataInitializer)
│       │   ├── controller/          # 控制器层
│       │   │   ├── auth/            # 认证接口
│       │   │   ├── reader/          # 读者服务
│       │   │   ├── opac/            # 图书检索
│       │   │   ├── circulation/     # 借还流通
│       │   │   ├── space/           # 空间预约
│       │   │   ├── community/       # 阅读社区
│       │   │   ├── activity/        # 活动管理
│       │   │   ├── ai/              # AI 服务
│       │   │   └── admin/           # 后台管理
│       │   ├── dto/                 # 数据传输对象
│       │   ├── entity/              # 实体类
│       │   ├── exception/           # 全局异常处理
│       │   ├── mapper/              # MyBatis Plus Mapper
│       │   ├── security/            # JWT + Spring Security
│       │   ├── service/             # 业务层
│       │   └── util/                # 工具类
│       └── resources/
│           ├── application.yml      # 主配置
│           ├── application-dev.yml  # 开发配置
│           ├── schema.sql           # 数据库建表脚本
│           ├── data.sql             # 字典数据初始化
│           └── mapper/              # MyBatis XML 映射
│
└── web/                             # 前端 Vue3 工程
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── api/                     # API 接口封装
        ├── components/              # 公共组件
        │   ├── common/              #   GlassCard 等通用组件
        │   └── layout/              #   门户/后台布局
        ├── composables/             # 组合式函数
        ├── pages/                   # 页面组件
        │   ├── auth/                #   登录/注册
        │   ├── portal/              #   C端门户
        │   │   ├── home/            #     首页
        │   │   ├── search/          #     检索
        │   │   ├── book/            #     图书详情
        │   │   ├── reader/          #     个人中心
        │   │   ├── space/           #     空间预约
        │   │   ├── activity/        #     活动
        │   │   ├── community/       #     社区
        │   │   └── ai/              #     AI对话
        │   └── admin/               #   B端后台
        │       ├── dashboard/       #     仪表盘
        │       ├── catalog/         #     采编管理
        │       ├── circulation/     #     借还管理
        │       ├── reader/          #     读者管理
        │       ├── space/           #     空间管理
        │       ├── activity/        #     活动管理
        │       ├── review/          #     内容审核
        │       ├── knowledge/       #     知识库
        │       └── settings/        #     系统设置
        ├── router/                  # 路由配置
        ├── stores/                  # Pinia 状态管理
        ├── styles/                  # 主题/全局样式
        └── utils/                   # 工具函数

```

## 技术栈

### 后端
- **Java 17** + **Spring Boot 3.x**
- **Spring AI** (DeepSeek 大模型 + Chroma 向量库)
- **MyBatis Plus 3.5.7**
- **Spring Security** + **JWT** (jjwt 0.12.5)
- **Redis** (spring-boot-starter-data-redis)
- **MySQL 8.0**
- **Lombok**, **Hutool 5.8.x**

### 前端
- **Vue 3.3+** + **Vite 5.x**
- **Element Plus 2.5+** (主题定制 - 清新绿色玻璃拟态)
- **Pinia** (状态管理)
- **Vue Router 4**
- **Axios**
- **ECharts 5** (数据大屏)
- **Markdown-it** (富文本笔记)

## API 接口

| 路径 | 说明 |
|------|------|
| `/api/auth/**` | 登录、注册 |
| `/api/reader/**` | 个人画像、信用积分、消息通知 |
| `/api/opac/**` | 联合检索、图书详情 |
| `/api/circulation/**` | 自助借还、续借、预约、逾期缴费 |
| `/api/space/**` | 座位/研讨室预约 |
| `/api/community/**` | 书评、打卡、书单、热榜 |
| `/api/ai/**` | 智能问答、AI导读、情感分析 |
| `/api/admin/**` | 采编、盘点、排班、统计大屏、知识库管理 |

## UI 风格

- **整体风格**：企业后台 · 清新明亮（OPPO 玻璃感）
- **主色调**：`#10b981` (清新绿色)
- **设计特征**：玻璃拟态卡片、柔和渐变背景、12-16px圆角、轻柔阴影
- **响应式**：适配桌面端与平板

## 联调约定

- **Token 传递**：`Authorization: Bearer <token>`
- **前端地址**：`http://localhost:5173`
- **后端地址**：`http://localhost:8080`
- **跨域配置**：后端 CORS 已允许前端地址，前端 Vite 已配置 proxy
