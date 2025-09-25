package com.example.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户实体
 */
@Entity
@Table(name = "users")
@Data
@EqualsAndHashCode(callSuper = true)
public class User extends PanacheEntity {
    
    /**
     * 用户名
     */
    @Column(unique = true, nullable = false, length = 50)
    public String username;
    
    /**
     * 密码（加密后）
     */
    @Column(nullable = false, length = 255)
    public String password;
    
    /**
     * 邮箱
     */
    @Column(unique = true, length = 100)
    public String email;
    
    /**
     * 昵称
     */
    @Column(length = 50)
    public String nickname;
    
    /**
     * 用户状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public UserStatus status = UserStatus.ACTIVE;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    public LocalDateTime updatedAt;
    
    /**
     * 最后登录时间
     */
    @Column(name = "last_login_at")
    public LocalDateTime lastLoginAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * 用户状态枚举
     */
    public enum UserStatus {
        ACTIVE,     // 激活
        INACTIVE,   // 未激活
        LOCKED,     // 锁定
        DELETED     // 已删除
    }
}