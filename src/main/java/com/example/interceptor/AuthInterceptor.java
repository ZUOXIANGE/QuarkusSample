package com.example.interceptor;

import com.example.common.ApiResponse;
import com.example.entity.User;
import com.example.service.TokenService;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 认证拦截器
 */
@Provider
@Priority(1000)
public class AuthInterceptor implements ContainerRequestFilter {
    
    @Inject
    TokenService tokenService;
    
    private static final Logger logger = LoggerFactory.getLogger(AuthInterceptor.class);
    
    /**
     * 不需要认证的路径
     */
    private static final List<String> EXCLUDED_PATHS = Arrays.asList(
        "/api/auth/login",
        "/api/auth/status",
        "/api/auth/register",
        "/h2-console",
        "/q/health",
        "/q/metrics",
        "/q/openapi",
        "/q/swagger-ui"
    );

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String path = requestContext.getUriInfo().getPath();
        
        // 检查是否为排除路径
        if (isExcludePath(path)) {
            return;
        }
        
        try {
            // 获取Authorization头
            String authHeader = requestContext.getHeaderString("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new RuntimeException("缺少Authorization头或格式不正确");
            }
            
            // 提取token
            String token = authHeader.substring(7); // 移除"Bearer "前缀
            
            // 验证token格式和有效性
            if (!tokenService.isTokenValid(token)) {
                throw new RuntimeException("无效的token");
            }
            
            // 提取用户ID
            Long userId = validateTokenAndGetUserId(token);
            if (userId == null) {
                throw new RuntimeException("无效的token");
            }
            
            // 验证用户是否存在且状态正常
            User user = User.findById(userId);
            if (user == null || user.status != User.UserStatus.ACTIVE) {
                throw new RuntimeException("用户不存在或已被禁用");
            }
            
            // 将用户ID存储到请求上下文中，供后续使用
            requestContext.setProperty("currentUserId", userId);
            
            logger.debug("认证成功，用户ID: {}", userId);
            
        } catch (Exception e) {
            logger.warn("认证失败: {}", e.getMessage());
            
            // 返回未授权响应
            ApiResponse<?> response = ApiResponse.unauthorized();
            Response unauthorizedResponse = Response.status(Response.Status.UNAUTHORIZED)
                    .entity(response)
                    .build();
            
            requestContext.abortWith(unauthorizedResponse);
        }
    }
    
    /**
     * 验证token并提取用户ID
     */
    private Long validateTokenAndGetUserId(String token) {
        try {
            // token格式: UUID_userId
            if (token == null || token.isEmpty()) {
                return null;
            }
            
            String[] parts = token.split("_");
            if (parts.length != 2) {
                return null;
            }
            
            // 验证UUID部分格式（32位十六进制字符）
            String uuidPart = parts[0];
            if (uuidPart.length() != 32 || !uuidPart.matches("[a-f0-9]+")) {
                return null;
            }
            
            // 提取用户ID
            return Long.parseLong(parts[1]);
            
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    /**
     * 检查是否为排除路径
     */
    private boolean isExcludePath(String path) {
        return EXCLUDED_PATHS.stream().anyMatch(path::startsWith);
    }
}