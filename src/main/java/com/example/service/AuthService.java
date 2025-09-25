package com.example.service;

import cn.dev33.satoken.stp.StpUtil;
import com.example.dto.LoginRequest;
import com.example.dto.LoginResponse;
import com.example.entity.User;
import com.example.exception.BusinessException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;

/**
 * 认证服务
 */
@ApplicationScoped
public class AuthService {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    
    @Inject
    TokenService tokenService;
    
    /**
     * 用户登录
     */
    @Transactional
    public LoginResponse login(LoginRequest request) {
        // 查找用户
        User user = User.find("username", request.username).firstResult();
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        
        // 验证密码
        if (!hashPassword(request.password).equals(user.password)) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        
        // 检查用户状态
        if (user.status != User.UserStatus.ACTIVE) {
            throw new BusinessException(403, "账户已被禁用");
        }
        
        // 登录成功，生成token（使用简单的UUID生成方式，避免Sa-Token上下文问题）
        String token = generateToken(user.id);
        
        // 更新最后登录时间
        user.lastLoginAt = LocalDateTime.now();
        
        // 构建响应
        LoginResponse response = new LoginResponse();
        response.token = token;
        response.expiresIn = 2592000L; // 30天
        
        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
        userInfo.id = user.id;
        userInfo.username = user.username;
        userInfo.nickname = user.nickname;
        userInfo.email = user.email;
        response.userInfo = userInfo;
        
        logger.info("用户登录成功: {}", user.username);
        return response;
    }
    
    /**
     * 生成简单的token
     */
    private String generateToken(Long userId) {
        return java.util.UUID.randomUUID().toString().replace("-", "") + "_" + userId;
    }
    
    /**
     * 用户登出
     */
    public String logout(String token) {
        // 使token失效
        if (token != null) {
            tokenService.invalidateToken(token);
        }
        return "登出成功";
    }
    
    /**
     * 获取当前登录用户信息
     */
    public LoginResponse.UserInfo getCurrentUser() {
        // 这里应该从请求上下文中获取当前用户ID
        // 暂时返回null，需要在Controller中处理
        return null;
    }
    
    /**
     * 检查是否登录
     */
    public boolean isLogin() {
        // 暂时返回false，因为我们没有实现完整的会话管理
        return false;
    }
    
    /**
     * 密码加密
     */
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }
}