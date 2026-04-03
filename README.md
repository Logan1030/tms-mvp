# TMS - 跨境物流运输管理系统

> 基于 Spring Boot + Vue3 的 TMS MVP 系统

## 技术栈

| 层级 | 技术 |
|-----|------|
| 后端 | Spring Boot 3.2 + MySQL + Redis |
| 前端 | Vue 3 + Element Plus + Pinia |
| 端口 | 后端 8080 / 前端 3000 |

## 快速启动

```bash
# 1. 初始化数据库
mysql -u root -p < tms.sql

# 2. 启动后端
cd tms-backend && mvn spring-boot:run

# 3. 启动前端
cd tms-frontend && npm install && npm run dev
```

## 登录

- 用户名: `admin`
- 密码: `admin123`

## 功能模块

- [x] Phase 1: 订单 CRUD
- [x] Phase 2: 审核 + 承运商 + 轨迹
- [x] Phase 3: 签收 + 异常 + 对账
- [x] Phase 4: 用户 + 权限 + 日志

## 订单状态机

```
CREATED → AUDITED → ASSIGNED → IN_TRANSIT → DELIVERED
         ↓ (驳回)
       REJECTED
```

## API 文档

详见后端 Controller。
