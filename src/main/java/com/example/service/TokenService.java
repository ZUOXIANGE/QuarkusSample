package com.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;

/**
 * Token管理服务
 */
@ApplicationScoped
public class TokenService {
    
    // 存储已失效的token
    private final Set<String> invalidatedTokens = ConcurrentHashMap.newKeySet();
    
    /**
     * 使token失效
     */
    public void invalidateToken(String token) {
        if (token != null) {
            invalidatedTokens.add(token);
        }
    }
    
    /**
     * 检查token是否有效
     */
    public boolean isTokenValid(String token) {
        return token != null && !invalidatedTokens.contains(token);
    }
    
    /**
     * 清理失效的token（可以定期调用）
     */
    public void clearInvalidatedTokens() {
        invalidatedTokens.clear();
    }
}