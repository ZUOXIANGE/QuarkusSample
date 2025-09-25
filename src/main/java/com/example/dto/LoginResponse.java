package com.example.dto;

import lombok.Data;

/**
 * 登录响应DTO
 */
@Data
public class LoginResponse {
    
    /**
     * 访问令牌
     */
    public String token;
    
    /**
     * 令牌类型
     */
    public String tokenType = "Bearer";
    
    /**
     * 过期时间（秒）
     */
    public Long expiresIn;
    
    /**
     * 用户信息
     */
    public UserInfo userInfo;
    
    @Data
    public static class UserInfo {
        public Long id;
        public String username;
        public String nickname;
        public String email;
    }
}