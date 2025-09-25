-- Create TODO table
CREATE TABLE IF NOT EXISTS todo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    completed BOOLEAN DEFAULT FALSE,
    priority VARCHAR(20) DEFAULT 'MEDIUM',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE,
    nickname VARCHAR(50),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP
);

-- 初始化数据脚本

-- 插入示例TODO数据
INSERT INTO todo (id, title, description, completed, priority, created_at, updated_at) VALUES 
(1, '学习Quarkus框架', '深入学习Quarkus微服务框架的核心概念和最佳实践', false, 'HIGH', '2024-01-15 10:00:00', '2024-01-15 10:00:00'),
(2, '完成项目文档', '编写项目的技术文档和用户手册', false, 'MEDIUM', '2024-01-15 11:00:00', '2024-01-15 11:00:00'),
(3, '代码重构', '重构现有代码，提高代码质量和可维护性', false, 'LOW', '2024-01-15 12:00:00', '2024-01-15 12:00:00'),
(4, '数据库集成', '配置H2数据库和JPA数据访问层', true, 'HIGH', '2024-01-14 09:00:00', '2024-01-15 09:30:00');

-- 插入示例用户数据
INSERT INTO users (id, username, password, email, nickname, status, created_at, updated_at) VALUES 
(1, 'admin', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'admin@example.com', '管理员', 'ACTIVE', '2024-01-15 08:00:00', '2024-01-15 08:00:00'),
(2, 'user1', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'user1@example.com', '用户1', 'ACTIVE', '2024-01-15 08:30:00', '2024-01-15 08:30:00');