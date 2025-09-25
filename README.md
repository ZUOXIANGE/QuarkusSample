# Quarkus TODO 应用

基于 Quarkus 框架的现代 Java TODO 应用，集成用户认证和任务管理功能。

## 技术栈

- **Java 21** + **Quarkus 3.6.4**
- **Hibernate ORM Panache** - 数据库操作
- **MapStruct** + **Lombok** - 代码生成
- **H2 数据库** - 内存存储
- **Sa-Token** - 用户认证

## 功能特性

- 🔐 用户注册/登录/登出
- ✅ TODO 增删改查
- 🎯 优先级管理（高/中/低）
- 📱 响应式 Web 界面
- 🔒 JWT 认证保护

## 快速开始

### 运行应用

```bash
# 开发模式（支持热重载）
mvn quarkus:dev
```

### 访问地址

- **主页**: http://localhost:8080
- **认证页面**: http://localhost:8080/auth.html
- **任务管理**: http://localhost:8080/todos.html
- **H2 控制台**: http://localhost:8080/h2-console

## API 接口

### 认证相关
```bash
POST /api/auth/register  # 用户注册
POST /api/auth/login     # 用户登录
POST /api/auth/logout    # 用户登出
GET  /api/auth/status    # 登录状态
```

### TODO 相关
```bash
GET    /api/todos        # 获取任务列表
POST   /api/todos        # 创建任务
PUT    /api/todos/{id}   # 更新任务
DELETE /api/todos/{id}   # 删除任务
PATCH  /api/todos/{id}/complete  # 标记完成
```

## 项目结构

```
src/main/java/com/example/
├── controller/          # REST 控制器
├── service/            # 业务逻辑
├── entity/             # 数据实体
├── dto/                # 数据传输对象
├── mapper/             # 数据访问层
├── config/             # 配置类
└── interceptor/        # 拦截器
```

## 开发说明

- 使用 JWT Token 进行用户认证
- 支持用户会话管理
- 数据库自动初始化
- 完整的单元测试覆盖

## 许可证

仅用于学习和演示目的。