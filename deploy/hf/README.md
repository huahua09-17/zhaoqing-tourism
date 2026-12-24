---
title: 肇庆文旅 · 山水砚都
emoji: 🏞️
colorFrom: green
colorTo: blue
sdk: docker
app_port: 7860
pinned: false
license: apache-2.0
---

# 肇庆文旅 · 山水砚都

基于 Spring Boot 3.4.5 的肇庆文旅 Web 应用，含智能导游「小庆」、文旅文创商城、RBAC 三角色权限控制与 26 处肇庆实景景点。

- 课程：Web应用开发综合实践
- 作者：何宇华（2520601502，计算机科学与技术5班）
- 指导教师：许亚菲

## 测试账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 管理员 | admin | admin123 |
| 策划员 | curator | curator123 |
| 游客 | tourist | tourist123 |
| 演示账号 | demo | 123456 |

自助注册：`/register`

## 主要页面

- `/` 首页、`/attractions` 景点、`/routes` 线路、`/shop` 文创商城
- `/guide` 智能导游「小庆」、`/h2-console` H2 数据库控制台

默认使用 H2 内存数据库，重启后恢复初始演示数据。

源码仓库：https://github.com/huahua09-17/zhaoqing-tourism
项目展示页：https://huahua09-17.github.io/zhaoqing-tourism/
