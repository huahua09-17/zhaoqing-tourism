# 肇庆文旅 · 山水砚都

《Web应用开发综合实践》（原《J2EE企业级应用开发》）课程考查作品：基于 Spring Boot 3 的肇庆文旅网站，内置智能导游「小庆」与文旅文创商城。

- 课程：Web应用开发综合实践
- 任课教师：许亚菲　|　上课地点：科创楼103
- 设计者：何宇华　|　学号：2520601502　|　班级：计算机科学与技术 5 班

## 功能概览

| 模块 | 说明 |
|---|---|
| 首页与地标导航 | 七星岩、星湖、蝴蝶谷、包公祠、德庆孔庙等真实地标融合背景，明确标注设计者姓名 |
| 景点巡礼 | 26 处肇庆代表性景区，支持关键词/分类/县市区组合筛选、景点详情与游客评论 |
| 精品线路与预约 | 5 条主题线路，登录后预约行程，由消息总线异步生成站内通知 |
| 智能导游「小庆」 | 意图识别、知识库检索、景点实体匹配与基于收藏/足迹的个性化推荐 |
| 文旅文创商城 | 38 件肇庆特色商品（裹蒸粽、端砚、鼎湖山茶、德庆肉桂等）、购物车、下单扣库存、订单管理 |
| 注册登录与权限 | BCrypt 加密；RBAC 角色—权限模型（23 个权限点），URL 级 + `@PreAuthorize` 方法级双重拦截 |
| 个人中心与后台 | 收藏、评论、预约、订单、通知、对话记录；策划员内容运营后台；管理员系统监控与权限矩阵 |

## 技术栈

- **核心**：Spring Boot 3.4.5、Spring MVC、Thymeleaf、Spring Data JPA / Hibernate、Spring Security 6、BCrypt、Validation
- **数据库**：H2 内存数据库（默认零配置启动）；提供 MySQL 8 Profile（`application-mysql.yml`）
- **加分技术**：Caffeine 缓存、`@Async` 异步任务、发布/订阅消息总线（含 RabbitMQ Profile）、Spring AOP 耗时统计、定时任务
- **资源**：70 张本地化真实摄影图片、Maven Wrapper、一键启动脚本

## 本地启动

环境要求：**JDK 17 或以上**（首次启动需联网下载 Maven 与依赖）。

- Windows：双击 `启动项目.bat`（自动检测 JDK 并使用项目自带 Maven Wrapper，无需安装 Maven）
- 命令行：`./mvnw spring-boot:run`（Windows 用 `mvnw.cmd spring-boot:run`）
- macOS / Linux：`./run.sh`
- IDEA / Eclipse：以 Maven 项目导入 `pom.xml`，运行 `ZhaoqingTourismApplication`

启动后访问 <http://localhost:8080/>；H2 控制台为 <http://localhost:8080/h2-console>（JDBC URL `jdbc:h2:mem:zhaoqingdb`，用户 `sa`，密码空）。

### 测试账号（密码均为 BCrypt 密文存储）

| 账号 | 密码 | 角色 | 权限说明 |
|---|---|---|---|
| `admin` | `admin123` | ADMIN | 全部权限、缓存与消息监控、用户与 RBAC 管理 |
| `curator` | `curator123` | CURATOR | 内容维护、评论审核、商品上下架（访问 `/admin/users` 返回 403） |
| `tourist` | `tourist123` | TOURIST | 收藏、评论、预约、咨询小庆、商城下单（访问 `/admin` 返回 403） |
| `demo` | `123456` | TOURIST | 设计者演示账号（何宇华） |

也可在 `/register` 页面自助注册，自动分配 TOURIST 角色。

## 部署到 Render（免费在线运行）

本仓库附带 `render.yaml`，可在 Render 上一键部署为可实际登录操作的在线网站：

1. 注册并登录 <https://render.com>（可用 GitHub 账号直接授权）。
2. 进入 Dashboard → **New +** → **Blueprint** → 连接本仓库。
3. Render 读取 `render.yaml` 后点击 **Apply**，等待 Maven 构建完成即获得 `https://<服务名>.onrender.com` 公网地址。
4. 也可选择 **New + → Web Service** → 连接本仓库 → Runtime 选 `Java`，Build Command 填 `./mvnw -B -DskipTests clean package`，Start Command 填 `java -jar target/zhaoqing-tourism-1.0.0.jar`。

说明：`application.yml` 中端口配置为 `${PORT:8080}`，本地默认 8080，云端自动读取 Render 注入的 `PORT` 环境变量。默认使用 H2 内存数据库，服务重启后数据恢复到初始测试数据，适合演示；如需持久化可激活 `mysql` Profile 并配置外部 MySQL。

> 免费层在长时间无访问后会休眠，首次打开需等待约 30–60 秒唤醒。

## 交付材料

- `项目说明文档/`：项目说明文档（含系统功能结构图、E-R 图、核心表结构、技术栈与总结反思）
- `系统演示视频/`：4 分 17 秒电脑录屏演示视频（含注册、三角色登录、403 权限隔离、缓存与消息监控、商城下单）
- `src/main/resources/sql/`：`schema.sql`（20 张表建表语句）与 `data.sql`（26 景区、5 线路、38 商品、42 评论、14 条小庆知识库、23 个权限点及加密测试账号）
