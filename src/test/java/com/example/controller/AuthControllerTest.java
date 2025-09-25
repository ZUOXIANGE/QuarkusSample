package com.example.controller;

import com.example.dto.LoginRequest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

/**
 * AuthController集成测试
 */
@QuarkusTest
class AuthControllerTest {

    @Test
    void testLogin_Success() {
        LoginRequest loginRequest = LoginRequest.builder()
                .username("user1")
                .password("password123")
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("data.token", notNullValue())
                .body("data.tokenType", is("Bearer"))
                .body("data.expiresIn", notNullValue())
                .body("data.userInfo.username", is("user1"))
                .body("data.userInfo.id", notNullValue());
    }

    @Test
    void testLogin_InvalidCredentials() {
        LoginRequest loginRequest = LoginRequest.builder()
                .username("nonexistent")
                .password("wrongpassword")
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(401)
                .body("success", is(false));
    }

    @Test
    void testLogin_EmptyUsername() {
        LoginRequest loginRequest = LoginRequest.builder()
                .username("")
                .password("password123")
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(400); // 验证失败
    }

    @Test
    void testLogin_EmptyPassword() {
        LoginRequest loginRequest = LoginRequest.builder()
                .username("user1")
                .password("")
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(400); // 验证失败
    }

    @Test
    void testLogin_NullRequest() {
        given()
                .contentType(ContentType.JSON)
                .body("{}")
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(400); // 验证失败
    }

    @Test
    void testCheckLoginStatus_NotLoggedIn() {
        given()
                .when()
                .get("/api/auth/status")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("data", is(false));
    }

    @Test
    void testLogout_WithoutLogin() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .post("/api/auth/logout")
                .then()
                .statusCode(401)
                .body("success", is(false));
    }

    @Test
    void testGetCurrentUser_WithoutLogin() {
        given()
                .when()
                .get("/api/auth/current-user")
                .then()
                .statusCode(401)
                .body("success", is(false));
    }

    @Test
    void testLoginLogoutFlow() {
        // 1. 先登录
        LoginRequest loginRequest = LoginRequest.builder()
                .username("user1")
                .password("password123")
                .build();

        String token = given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .extract()
                .path("data.token");

        // 2. 检查登录状态
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/auth/status")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("data", is(true));

        // 3. 获取当前用户信息
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/auth/current-user")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("data.username", is("user1"))
                .body("data.id", notNullValue());

        // 4. 登出
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .when()
                .post("/api/auth/logout")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("data", is("登出成功"));

        // 5. 验证登出后状态
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/auth/status")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("data", is(false));
    }

    @Test
    void testInvalidToken() {
        given()
                .header("Authorization", "Bearer invalid-token")
                .when()
                .get("/api/auth/current-user")
                .then()
                .statusCode(401)
                .body("success", is(false));
    }

    @Test
    void testMalformedAuthorizationHeader() {
        given()
                .header("Authorization", "InvalidFormat token")
                .when()
                .get("/api/auth/current-user")
                .then()
                .statusCode(401)
                .body("success", is(false));
    }
}