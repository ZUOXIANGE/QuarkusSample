package com.example.repository;

import com.example.entity.Todo;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * TODO数据访问层Repository
 */
@ApplicationScoped
public class TodoRepository implements PanacheRepository<Todo> {
    
    /**
     * 根据完成状态查询TODO
     */
    public List<Todo> findByCompleted(Boolean completed) {
        return find("completed", completed).list();
    }
    
    /**
     * 根据优先级查询TODO
     */
    public List<Todo> findByPriority(Todo.Priority priority) {
        return find("priority", priority).list();
    }
    
    /**
     * 根据标题模糊查询TODO
     */
    public List<Todo> findByTitleContaining(String title) {
        return find("title like ?1", "%" + title + "%").list();
    }
    
    /**
     * 查询所有未完成的TODO，按优先级和创建时间排序
     */
    public List<Todo> findIncompleteOrderByPriorityAndCreatedAt() {
        return find("completed = false order by priority desc, createdAt asc").list();
    }
    
    /**
     * 统计指定状态的TODO数量
     */
    public long countByCompleted(Boolean completed) {
        return count("completed", completed);
    }
}