package com.example.service;

import com.example.dto.LoginRequest;
import com.example.dto.LoginResponse;
import com.example.entity.User;
import com.example.exception.BusinessException;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.TestTransaction;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AuthService 纯单元测试
 * 只测试业务逻辑，不涉及Sa-Token
 */
@QuarkusTest
class AuthServiceUnitTest {

    @Inject
    AuthService authService;

    private LoginRequest loginRequest;
    private User testUser;

    @BeforeEach
    @Transactional
    void setUp() {
        // 清理现有数据
        User.deleteAll();
        
        // 创建测试用户
        testUser = new User();
        testUser.username = "testuser";
        testUser.password = hashPassword("password123");
        testUser.email = "test@example.com";
        testUser.nickname = "测试用户";
        testUser.status = User.UserStatus.ACTIVE;
        testUser.persist();

        // 创建登录请求
        loginRequest = LoginRequest.builder()
                .username("testuser")
                .password("password123")
                .build();
    }

    @Test
    @TestTransaction
    void testLogin_InvalidUsername() {
        // Given
        LoginRequest invalidRequest = LoginRequest.builder()
                .username("nonexistent")
                .password("password123")
                .build();

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> authService.login(invalidRequest));
        assertEquals("用户名或密码错误", exception.getMessage());
        assertEquals(401, exception.getCode());
    }

    @Test
    @TestTransaction
    void testLogin_InvalidPassword() {
        // Given
        LoginRequest invalidRequest = LoginRequest.builder()
                .username("testuser")
                .password("wrongpassword")
                .build();

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> authService.login(invalidRequest));
        assertEquals("用户名或密码错误", exception.getMessage());
        assertEquals(401, exception.getCode());
    }

    @Test
    @TestTransaction
    void testLogin_InactiveUser() {
        // Given - 创建非活跃用户
        User inactiveUser = new User();
        inactiveUser.username = "inactive";
        inactiveUser.password = hashPassword("password123");
        inactiveUser.email = "inactive@example.com";
        inactiveUser.nickname = "非活跃用户";
        inactiveUser.status = User.UserStatus.INACTIVE;
        inactiveUser.persist();

        LoginRequest inactiveRequest = LoginRequest.builder()
                .username("inactive")
                .password("password123")
                .build();

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> authService.login(inactiveRequest));
        assertEquals("账户已被禁用", exception.getMessage());
        assertEquals(403, exception.getCode());
    }

    @Test
    @TestTransaction
    void testLogin_UserValidation() {
        // 测试用户查找逻辑
        User foundUser = User.find("username", "testuser").firstResult();
        assertNotNull(foundUser);
        assertEquals("testuser", foundUser.username);
        assertEquals(hashPassword("password123"), foundUser.password);
        assertEquals(User.UserStatus.ACTIVE, foundUser.status);
    }

    @Test
    @TestTransaction
    void testPasswordHashing() {
        // 测试密码哈希功能
        String password = "password123";
        String hashedPassword = hashPassword(password);
        
        assertNotNull(hashedPassword);
        assertEquals(64, hashedPassword.length()); // SHA-256 produces 64 hex characters
        assertEquals(hashedPassword, hashPassword(password)); // 相同密码应产生相同哈希
    }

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