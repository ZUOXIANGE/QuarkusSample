package com.example.scheduler;

import com.example.entity.Todo;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

/**
 * TODO清理定时任务
 * 每天凌晨2点执行，清理30天前的已完成TODO
 */
@ApplicationScoped
public class TodoCleanupScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(TodoCleanupScheduler.class);
    
    @Inject
    EntityManager entityManager;
    
    /**
     * 清理30天前的已完成TODO
     * 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanupCompletedTodos() {
        logger.info("开始执行TODO清理任务");
        
        try {
            // 计算30天前的时间
            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
            
            // 查询30天前的已完成TODO
            List<Todo> completedTodos = entityManager.createQuery(
                    "SELECT t FROM Todo t WHERE t.completed = true AND t.updatedAt < :cutoffDate", 
                    Todo.class)
                    .setParameter("cutoffDate", thirtyDaysAgo)
                    .getResultList();
            
            if (completedTodos.isEmpty()) {
                logger.info("没有需要清理的已完成TODO");
                return;
            }
            
            // 批量删除
            int deletedCount = entityManager.createQuery(
                    "DELETE FROM Todo t WHERE t.completed = true AND t.updatedAt < :cutoffDate")
                    .setParameter("cutoffDate", thirtyDaysAgo)
                    .executeUpdate();
            
            logger.info("TODO清理任务完成，共清理了 {} 个已完成的TODO", deletedCount);
            
        } catch (Exception e) {
            logger.error("TODO清理任务执行失败", e);
        }
    }
    
    /**
     * 手动触发清理任务（用于测试）
     * 每分钟执行一次（仅在开发环境启用）
     */
    @Scheduled(cron = "0 */5 * * * ?", identity = "manual-cleanup")
    @Transactional
    public void manualCleanupForTesting() {
        // 仅在开发环境执行
        if (!"dev".equals(System.getProperty("quarkus.profile", "dev"))) {
            return;
        }
        
        logger.debug("执行手动清理任务（测试用）");
        
        try {
            // 清理1分钟前的已完成TODO（用于测试）
            LocalDateTime oneMinuteAgo = LocalDateTime.now().minusMinutes(1);
            
            int deletedCount = entityManager.createQuery(
                    "DELETE FROM Todo t WHERE t.completed = true AND t.updatedAt < :cutoffDate")
                    .setParameter("cutoffDate", oneMinuteAgo)
                    .executeUpdate();
            
            if (deletedCount > 0) {
                logger.debug("手动清理任务完成，清理了 {} 个已完成的TODO", deletedCount);
            }
            
        } catch (Exception e) {
            logger.error("手动清理任务执行失败", e);
        }
    }
    
    /**
     * 获取清理统计信息
     */
    @Transactional
    public CleanupStats getCleanupStats() {
        try {
            // 统计总TODO数量
            Long totalCount = entityManager.createQuery(
                    "SELECT COUNT(t) FROM Todo t", Long.class)
                    .getSingleResult();
            
            // 统计已完成TODO数量
            Long completedCount = entityManager.createQuery(
                    "SELECT COUNT(t) FROM Todo t WHERE t.completed = true", Long.class)
                    .getSingleResult();
            
            // 统计30天前的已完成TODO数量
            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
            Long oldCompletedCount = entityManager.createQuery(
                    "SELECT COUNT(t) FROM Todo t WHERE t.completed = true AND t.updatedAt < :cutoffDate", Long.class)
                    .setParameter("cutoffDate", thirtyDaysAgo)
                    .getSingleResult();
            
            return new CleanupStats(totalCount, completedCount, oldCompletedCount);
            
        } catch (Exception e) {
            logger.error("获取清理统计信息失败", e);
            return new CleanupStats(0L, 0L, 0L);
        }
    }
    
    /**
     * 清理统计信息
     */
    public static class CleanupStats {
        private final Long totalTodos;
        private final Long completedTodos;
        private final Long oldCompletedTodos;
        
        public CleanupStats(Long totalTodos, Long completedTodos, Long oldCompletedTodos) {
            this.totalTodos = totalTodos;
            this.completedTodos = completedTodos;
            this.oldCompletedTodos = oldCompletedTodos;
        }
        
        public Long getTotalTodos() {
            return totalTodos;
        }
        
        public Long getCompletedTodos() {
            return completedTodos;
        }
        
        public Long getOldCompletedTodos() {
            return oldCompletedTodos;
        }
    }
}