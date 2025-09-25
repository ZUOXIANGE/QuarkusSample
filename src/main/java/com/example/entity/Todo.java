package com.example.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * TODO实体类
 */
@Entity
@Table(name = "todo")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Todo extends PanacheEntity {
    
    /**
     * 标题
     */
    @Column(nullable = false, length = 200)
    public String title;
    
    /**
     * 描述
     */
    @Column(columnDefinition = "TEXT")
    public String description;
    
    /**
     * 是否完成
     */
    @Column(nullable = false)
    @Builder.Default
    public Boolean completed = false;
    
    /**
     * 优先级
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Priority priority = Priority.MEDIUM;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * 优先级枚举
     */
    public enum Priority {
        LOW, MEDIUM, HIGH
    }
    
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}