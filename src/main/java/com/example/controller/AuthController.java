package com.example.controller;

import com.example.common.ApiResponse;
import com.example.dto.LoginRequest;
import com.example.dto.LoginResponse;
import com.example.entity.User;
import com.example.service.AuthService;
import com.example.service.TokenService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * 认证控制器
 */
@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "用户认证", description = "用户登录、登出和认证相关操作")
public class AuthController {
    
    @Inject
    AuthService authService;
    
    @Inject
    TokenService tokenService;
    
    /**
     * 用户登录
     */
    @POST
    @Path("/login")
    @Operation(summary = "用户登录", description = "用户登录接口")
    @APIResponses(value = {
        @APIResponse(responseCode = "200", description = "登录成功",
            content = @Content(schema = @Schema(implementation = com.example.common.ApiResponse.class))),
        @APIResponse(responseCode = "401", description = "登录失败")
    })
    public ApiResponse<LoginResponse> login(@Valid LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ApiResponse.success(response);
    }
    
    /**
     * 用户登出
     */
    @POST
    @Path("/logout")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "用户登出", description = "用户登出系统")
    @APIResponses(value = {
        @APIResponse(responseCode = "200", description = "登出成功",
            content = @Content(schema = @Schema(implementation = com.example.common.ApiResponse.class)))
    })
    public ApiResponse<String> logout(@Context ContainerRequestContext requestContext) {
        try {
            // 从Authorization头中获取token
            String authHeader = requestContext.getHeaderString("Authorization");
            String token = null;
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
            }
            
            String result = authService.logout(token);
            return ApiResponse.success(result);
        } catch (Exception e) {
            // 如果没有token或token无效，仍然返回成功（幂等操作）
            return ApiResponse.success("登出成功");
        }
    }
    
    /**
     * 获取当前登录用户信息
     */
    @GET
    @Path("/current-user")
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息")
    @APIResponses(value = {
        @APIResponse(responseCode = "200", description = "成功获取用户信息",
            content = @Content(schema = @Schema(implementation = com.example.common.ApiResponse.class))),
        @APIResponse(responseCode = "401", description = "未登录")
    })
    public ApiResponse<LoginResponse.UserInfo> getCurrentUser(@Context ContainerRequestContext requestContext) {
        // 从请求上下文中获取当前用户ID
        Long currentUserId = (Long) requestContext.getProperty("currentUserId");
        if (currentUserId == null) {
            return ApiResponse.unauthorized();
        }
        
        // 根据用户ID获取用户信息
        User user = User.findById(currentUserId);
        if (user == null) {
            return ApiResponse.unauthorized();
        }
        
        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
        userInfo.id = user.id;
        userInfo.username = user.username;
        userInfo.nickname = user.nickname;
        userInfo.email = user.email;
        
        return ApiResponse.success(userInfo);
    }
    
    /**
     * 检查登录状态
     */
    @GET
    @Path("/status")
    @Operation(summary = "检查登录状态", description = "检查用户当前的登录状态")
    @APIResponses(value = {
        @APIResponse(responseCode = "200", description = "成功获取登录状态",
            content = @Content(schema = @Schema(implementation = com.example.common.ApiResponse.class))),
        @APIResponse(responseCode = "401", description = "未登录")
    })
    public ApiResponse<Boolean> checkLoginStatus(@Context ContainerRequestContext requestContext) {
        // 从Authorization头中获取token
        String authHeader = requestContext.getHeaderString("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ApiResponse.success(false);
        }
        
        String token = authHeader.substring(7);
        
        // 检查token是否有效
        if (!tokenService.isTokenValid(token)) {
            return ApiResponse.success(false);
        }
        
        // 验证token格式并提取用户ID
        if (!token.contains("_")) {
            return ApiResponse.success(false);
        }
        
        try {
            String[] parts = token.split("_");
            Long userId = Long.parseLong(parts[1]);
            
            // 验证用户是否存在且状态正常
            User user = User.findById(userId);
            boolean isLogin = user != null && user.status == User.UserStatus.ACTIVE;
            return ApiResponse.success(isLogin);
        } catch (Exception e) {
            return ApiResponse.success(false);
        }
    }
}