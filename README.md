<div align="center">

# 同学带一下

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.11-green?style=flat-square&logo=springboot)
![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5.17-red?style=flat-square)
![Sa-Token](https://img.shields.io/badge/Sa--Token-1.46.0-blue?style=flat-square)
![Vue](https://img.shields.io/badge/Vue-3.5-brightgreen?style=flat-square&logo=vue.js)
![uni-app](https://img.shields.io/badge/uni--app-3.0-2b7fff?style=flat-square)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-7.x-DC382D?style=flat-square&logo=redis&logoColor=white)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)](LICENSE)

**基于 Spring Boot 3 + Vue 3 + uni-app 的校园代取快递平台**

学生发单 · 骑手接单 · 钱包结算 · AI 客服 · 风控管理

[项目地址](https://github.com/ALu9740/txdyx) | [问题反馈](https://github.com/ALu9740/txdyx/issues) | [联系作者](mailto:alu9740@163.com)

</div>

## 项目简介

「同学带一下」是一个面向高校校园场景的代取快递平台，采用前后端分离架构。学生可以发布代取快递订单并支付赏金，学生骑手利用课余时间接单配送，平台提供钱包交易、骑手信用、协议签署、智能客服、风控预警等完整能力，并配备功能齐全的管理后台。

项目采用 Maven 多模块分层设计，业务边界清晰，适合作为校园服务类项目、课程设计或毕业设计的学习参考。

## 功能特性

### C 端（用户 / 骑手，uni-app H5）

| 模块 | 说明 |
| --- | --- |
| 账号体系 | 邮箱验证码注册 / 登录 / 重置密码，支持文字点选、滑块、旋转三种行为验证码 |
| 发单 | 选择驿站、宿舍四级级联地址、期望送达时间，填写物品信息并支付赏金 |
| 接单大厅 | 查看待接单订单，骑手一键接单，接单后进入配送流程 |
| 订单管理 | 我的订单 / 我的接单、订单详情、进度追踪、取消订单、确认完成 |
| 钱包 | 余额查询、充值、提现、流水明细，单笔限额校验，防透支 |
| 骑手中心 | 骑手申请、审核状态查询、信用分展示、接单统计 |
| 智能客服 | AI 自动回复与转人工工单无缝衔接，人工介入后暂停 AI 回复 |
| 公告与协议 | 公告中心、协议签署拦截，未签署协议无法进入主要页面 |
| 主题 | 浅色 / 深色 / 自动三态，自动模式按 18:00–次日 6:00 规则切换 |

### B 端（管理后台，Vue 3 + Element Plus）

| 模块 | 说明 |
| --- | --- |
| 数据看板 | 订单趋势、状态分布、驿站与骑手排名、实时统计、智能问数 |
| 用户管理 | 用户列表、状态管理、角色分配、头像审核与违规恢复 |
| 骑手管理 | 骑手申请审核、骑手列表、禁用启用、信用分查看 |
| 订单管理 | 订单列表、多条件筛选、订单详情、取消订单 |
| 地址管理 | 驿站管理、宿舍区 / 楼栋 / 楼层 / 房间四级维护 |
| 钱包管理 | 全量流水查询、类型与状态筛选、用户信息联表 |
| 风控中心 | 批量注册、高频取消、互接刷单、资金闭环等异常检测与处置 |
| 人工客服 | 客服工单列表、实时对话、回复与关闭工单 |
| 内容管理 | 公告发布（Markdown、置顶、草稿 / 下线）、协议版本管理与签署记录 |
| 系统管理 | RBAC 角色 / 菜单、系统配置、AI 模型配置、操作日志（脱敏 / 导出） |

## 系统截图

### C 端

| 登录 | 首页 | 发布订单 |
| --- | --- | --- |
| ![C端登录](docs/images/c-login.png) | ![C端首页](docs/images/c-home.png) | ![发布订单](docs/images/c-publish.png) |

| 我的订单 | 我的钱包 | 智能客服 |
| --- | --- | --- |
| ![我的订单](docs/images/c-orders.png) | ![我的钱包](docs/images/c-wallet.png) | ![智能客服](docs/images/c-service.png) |

### B 端

| 数据看板 | 订单管理 |
| --- | --- |
| ![数据看板](docs/images/admin-dashboard.png) | ![订单管理](docs/images/admin-orders.png) |

| 骑手管理 | 风控中心 | 人工客服 |
| --- | --- | --- |
| ![骑手管理](docs/images/admin-riders.png) | ![风控中心](docs/images/admin-risk.png) | ![人工客服](docs/images/admin-service.png) |

## 技术栈

### 后端

| 技术 | 版本 | 说明 |
| --- | --- | --- |
| Spring Boot | 3.5.11 | 基础框架，开启虚拟线程 |
| Java | 21 | 开发语言 |
| MyBatis-Plus | 3.5.17 | ORM 框架，逻辑删除与分页 |
| Sa-Token | 1.46.0 | 登录认证与权限校验 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 6.0+ | 会话、验证码、缓存 |
| RabbitMQ | 3.x（可选） | 订单延迟队列，未启用时由定时任务兜底 |
| MinIO | 8.5.17 | 头像、骑手凭证、订单照片存储 |
| TIANAI-CAPTCHA | 1.5.5 | 行为验证码（文字点选 / 滑块 / 旋转） |
| Hutool | 5.8.47 | Java 工具类库 |
| MapStruct | 1.6.3 | 实体与 VO / DTO 转换 |
| Lombok | 1.18.48 | 简化样板代码 |
| Apache POI | 5.2.5 | Excel 导出 |
| 阿里云百炼 | DashScope | AI 大模型（OpenAI 兼容接口） |

### B 端管理后台

| 技术 | 版本 | 说明 |
| --- | --- | --- |
| Vue | 3.5 | 前端框架 |
| Vite | 6.3 | 构建工具 |
| Element Plus | 2.14 | UI 组件库 |
| Pinia | 3.0 | 状态管理 |
| Vue Router | 4.5 | 路由管理 |
| ECharts | 5.6 | 数据可视化 |
| Axios | 1.7 | HTTP 客户端 |

### C 端 H5

| 技术 | 版本 | 说明 |
| --- | --- | --- |
| uni-app | 3.0（Vue 3） | 跨端应用框架 |
| uni-ui | 1.5.12 | UI 组件库 |
| Sass | 1.77 | 样式预处理 |
| Vite | 5.2 | 构建工具 |

## 项目结构

```
txdyx
├── backend
│   ├── db                                # 数据库脚本
│   │   ├── txdyx.sql                     # 建库建表脚本
│   │   └── init-data.sql                 # 初始化数据（角色/菜单/管理员/驿站/宿舍等）
│   └── txdyx-server                      # 后端 Maven 多模块工程
│       ├── txdyx-common                  # 公共基础：统一响应、全局异常、鉴权、Redis/MinIO 工具、验证码资源
│       ├── txdyx-system                  # 系统管理：RBAC、公告、协议、操作日志、系统配置
│       ├── txdyx-user                    # 用户：注册登录、邮箱验证码、头像审核
│       ├── txdyx-dict                    # 数据字典：驿站、宿舍四级数据
│       ├── txdyx-wallet                  # 钱包：余额、流水、充值提现
│       ├── txdyx-rider                   # 骑手：申请、审核、信用分
│       ├── txdyx-order                   # 订单：状态机、超时处理、延迟队列
│       ├── txdyx-ai                      # AI：发单助手、智能客服、风控、自然语言查数
│       ├── txdyx-admin                   # 启动模块：聚合所有模块，唯一可运行入口
│       └── pom.xml                       # 父 POM
├── frontend
│   ├── admin                             # B 端管理后台（Vue 3 + Element Plus）
│   │   └── src
│   │       ├── api                       # 接口定义
│   │       ├── components                # 公共组件
│   │       ├── layout                    # 布局
│   │       ├── router                    # 路由
│   │       ├── stores                    # Pinia 状态
│   │       ├── styles                    # 全局样式
│   │       ├── utils                     # 工具函数
│   │       └── views                     # 页面
│   └── client                            # C 端 H5（uni-app）
│       └── src
│           ├── api                       # 接口定义
│           ├── components                # 公共组件
│           ├── pages                     # 页面
│           ├── static                    # 静态资源
│           └── utils                     # 工具函数
├── docs
│   └── images                            # README 界面截图
├── LICENSE
└── README.md
```

## 核心设计

- **订单状态机**：待支付 → 待接单 → 已接单 → 配送中 → 已送达 → 已完成 / 已取消，状态流转使用条件更新防止并发重复操作。
- **钱包并发安全**：余额变动在事务内通过 `FOR UPDATE` 行锁串行化，按「锁行 → 校验防透支 → 更新余额 → 写流水」四步执行，保证流水前后余额连续。
- **缓存策略**：纯 Redis Cache-Aside，空值哨兵防穿透、互斥锁重建防击穿、TTL 随机抖动防雪崩，多维度数据采用版本号整体失效。
- **延迟任务双保险**：RabbitMQ TTL + 死信队列实现订单超时取消 / 超时完成，MQ 关闭时由 `@Scheduled` 定时任务兜底。
- **权限分层**：Sa-Token 三层校验——登录校验、B 端角色校验（超管 / 管理员 / 运营）、系统设置接口仅超管可访问。
- **协议与合规**：协议版本化管理，C 端主要页面签署拦截，签署记录留存 IP；操作日志脱敏并保留 180 天。

## 快速开始

### 环境准备

- JDK 21+
- Maven 3.9+
- MySQL 8.0+
- Redis 6.0+
- Node.js 18+
- MinIO（头像、凭证、订单照片）
- RabbitMQ（可选，默认关闭）

### 1. 克隆项目

```bash
git clone git@github.com:ALu9740/txdyx.git
cd txdyx
```

### 2. 初始化数据库

```bash
mysql -u root -p < backend/db/txdyx.sql
mysql -u root -p < backend/db/init-data.sql
```

`txdyx.sql` 负责建库建表，`init-data.sql` 写入角色、菜单、超级管理员、示例驿站与宿舍数据，并修正数据库时区为 `+8:00`。

### 3. 配置后端环境变量

复制 `backend/.env.example` 为 `backend/.env`，按实际环境填写：

```bash
copy backend\.env.example backend\.env
```

推荐在 IntelliJ IDEA 中安装 EnvFile 插件，并在 Run Configuration 中勾选该 `.env` 文件。

### 4. 启动后端

```bash
cd backend/txdyx-server
mvn clean package -DskipTests
cd txdyx-admin
mvn spring-boot:run
```

后端默认运行在 `http://localhost:8079`。

### 5. 启动前端

B 端管理后台：

```bash
cd frontend/admin
npm install
npm run dev
```

访问 `http://localhost:5173/admin/login`。

C 端 H5：

```bash
cd frontend/client
npm install
npm run dev:h5
```

访问 `http://localhost:5174`。

### 默认账号

| 账号（学号） | 密码 | 说明 |
| --- | --- | --- |
| 2355010122 | admin123 | 超级管理员，可登录 B 端管理后台 |

> 学生账号请通过 C 端注册，注册与找回密码依赖邮箱 SMTP，需先配置邮件参数。

## 配置说明

### 后端环境变量

| 变量 | 说明 | 默认值 |
| --- | --- | --- |
| `MYSQL_HOST` / `MYSQL_PORT` | 数据库地址与端口 | `localhost` / `3306` |
| `MYSQL_DB` | 数据库名 | `txdyx` |
| `MYSQL_USER` / `MYSQL_PASSWORD` | 数据库账号密码 | `root` / 空 |
| `REDIS_HOST` / `REDIS_PORT` | Redis 地址与端口 | `localhost` / `6379` |
| `REDIS_PASSWORD` | Redis 密码 | 空 |
| `REDIS_DB` | Redis 数据库索引 | `0` |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | 发件邮箱与 SMTP 授权码 | 空 |
| `MQ_ENABLED` | 是否启用 RabbitMQ 延迟队列 | `false` |
| `RABBITMQ_*` | RabbitMQ 连接信息 | 本地默认值 |
| `MINIO_ENDPOINT` | MinIO 服务地址 | `http://localhost:9000` |
| `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` | MinIO 账号密钥 | `minioadmin` |
| `MINIO_BUCKET` | 存储桶名称 | `txdyx` |
| `SSL_ENABLED` | 是否启用 HTTPS | `false` |

### B 端系统配置

部署后可在「系统设置 → 系统配置」中在线维护以下内容，无需修改配置文件：

- **邮件配置**：SMTP 主机、端口、账号、授权码、SSL 开关，支持发送测试邮件。
- **验证码类型**：文字点选 / 滑块 / 旋转，切换后 C 端登录、注册、找回密码即时生效。
- **AI 模型配置**：「系统设置 → AI 模型配置」中填写百炼 API Key，可切换默认模型、启停模型并测试连通性。

## 部署

生产环境推荐使用 Nginx + HTTPS + systemd 常驻 Jar 的方式部署，C 端、B 端与后端共用同一域名：

| 路径 | 目标 |
| --- | --- |
| `/` | C 端 H5 静态文件 |
| `/admin/` | B 端管理后台静态文件 |
| `/api/` | 后端服务（`http://127.0.0.1:8079`） |
| `/minio/` | MinIO 预签名图片地址 |

构建命令：

```bash
# 后端
cd backend/txdyx-server
mvn clean package -DskipTests
# 产物：txdyx-admin/target/txdyx-admin-0.1.0-SNAPSHOT.jar

# B 端（构建基址为 /admin/）
cd frontend/admin
npm install
npm run build

# C 端
cd frontend/client
npm install
npm run build:h5
```

## 开发指南

### 新增业务模块

1. 在 `txdyx-server` 下新建 Maven 子模块，并在父 POM 的 `<modules>` 与依赖管理中注册。
2. 按 `entity / mapper / service / controller / dto / vo / convert` 分层编写代码，包名统一为 `com.txdyx.<module>`。
3. Mapper XML 统一放在模块 `resources/mapper` 目录下，SQL 使用独立 XML 文件维护。
4. 实体与 VO / DTO 转换优先使用 MapStruct `Convert` 接口，避免手写赋值遗漏字段。
5. 业务错误码统一在实现 `IErrorCode` 的枚举中定义，不在业务代码中硬编码提示文案。

### 编码约定

- DTO / VO 类命名分别以 `DTO`、`VO` 结尾。
- 逻辑删除字段统一为 `is_deleted`。
- 分页查询由 Mapper 返回 `Page / IPage`，Service 层统一包装为 `PageResult`。
- 提交信息采用 Conventional Commits 中文风格，例如 `feat: 新增钱包流水查询`。

## 更新日志

### v0.1.0（2026-12-03）

- 完成校园代取快递核心业务：发单、接单、配送、确认完成与取消
- 完成用户注册登录、邮箱验证码、行为验证码与头像审核
- 完成骑手申请审核、信用分与接单管理
- 完成钱包余额、流水、充值提现与订单赏金结算
- 完成驿站与宿舍四级数据管理
- 完成公告、协议签署拦截与签署记录统计
- 完成 AI 发单助手、智能客服、转人工工单、风控检测与智能问数
- 完成管理后台数据看板、RBAC 权限与操作日志
- 接入 Redis 缓存、RabbitMQ 延迟队列与 MinIO 对象存储

## 贡献指南

1. Fork 本仓库
2. 创建特性分支（`git checkout -b feature/your-feature`）
3. 提交更改（`git commit -m 'feat: 你的功能描述'`）
4. 推送分支（`git push origin feature/your-feature`）
5. 创建 Pull Request

## 开源协议

本项目基于 [MIT License](LICENSE) 开源，你可以自由地使用、修改、分发本项目，但需保留原始版权声明。

## 联系作者

- **作者**：ALu9740
- **邮箱**：[alu9740@163.com](mailto:alu9740@163.com)
- **GitHub**：[https://github.com/ALu9740](https://github.com/ALu9740)
- **问题反馈**：[GitHub Issues](https://github.com/ALu9740/txdyx/issues)

---

<div align="center">

**如果这个项目对你有帮助，欢迎点一个 Star 支持一下！**

</div>
