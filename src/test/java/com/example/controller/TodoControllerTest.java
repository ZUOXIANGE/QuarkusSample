package com.example.controller;

import com.example.dto.TodoCreateRequest;
import com.example.dto.TodoUpdateRequest;
import com.example.entity.Todo;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.Matchers.greaterThan;

/**
 * TodoController集成测试
 */
@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TodoControllerTest {

    private static Long createdTodoId;

    @Test
    @Order(1)
    void testCreateTodo() {
        TodoCreateRequest request = TodoCreateRequest.builder()
                .title("集成测试任务")
                .description("这是一个集成测试任务")
                .priority(Todo.Priority.HIGH)
                .build();

        createdTodoId = given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/todos")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("message", is("TODO创建成功"))
                .body("data.title", is("集成测试任务"))
                .body("data.description", is("这是一个集成测试任务"))
                .body("data.priority", is("HIGH"))
                .body("data.completed", is(false))
                .body("data.id", notNullValue())
                .extract()
                .path("data.id");
    }

    @Test
    @Order(2)
    void testGetAllTodos() {
        given()
                .when()
                .get("/api/todos")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("data", notNullValue())
                .body("data.size()", greaterThan(0));
    }

    @Test
    @Order(3)
    void testGetTodoById() {
        given()
                .pathParam("id", createdTodoId)
                .when()
                .get("/api/todos/{id}")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("data.id", is(createdTodoId.intValue()))
                .body("data.title", is("集成测试任务"))
                .body("data.description", is("这是一个集成测试任务"))
                .body("data.priority", is("HIGH"))
                .body("data.completed", is(false));
    }

    @Test
    @Order(4)
    void testGetTodoById_NotFound() {
        given()
                .pathParam("id", 99999)
                .when()
                .get("/api/todos/{id}")
                .then()
                .statusCode(404)
                .body("success", is(false));
    }

    @Test
    @Order(5)
    void testUpdateTodo() {
        TodoUpdateRequest updateRequest = TodoUpdateRequest.builder()
                .title("更新后的集成测试任务")
                .description("这是更新后的集成测试任务描述")
                .priority(Todo.Priority.MEDIUM)
                .build();

        given()
                .contentType(ContentType.JSON)
                .pathParam("id", createdTodoId)
                .body(updateRequest)
                .when()
                .put("/api/todos/{id}")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("message", is("TODO更新成功"))
                .body("data.title", is("更新后的集成测试任务"))
                .body("data.description", is("这是更新后的集成测试任务描述"))
                .body("data.priority", is("MEDIUM"));
    }

    @Test
    @Order(6)
    void testUpdateTodo_NotFound() {
        TodoUpdateRequest updateRequest = TodoUpdateRequest.builder()
                .title("不存在的任务")
                .build();

        given()
                .contentType(ContentType.JSON)
                .pathParam("id", 99999)
                .body(updateRequest)
                .when()
                .put("/api/todos/{id}")
                .then()
                .statusCode(404)
                .body("success", is(false));
    }

    @Test
    @Order(7)
    void testMarkTodoAsCompleted() {
        given()
                .pathParam("id", createdTodoId)
                .when()
                .put("/api/todos/{id}/complete")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("message", is("TODO标记完成"))
                .body("data.completed", is(true));
    }

    @Test
    @Order(8)
    void testMarkTodoAsCompleted_NotFound() {
        given()
                .pathParam("id", 99999)
                .when()
                .put("/api/todos/{id}/complete")
                .then()
                .statusCode(404)
                .body("success", is(false));
    }

    @Test
    @Order(9)
    void testGetTodosByCompleted() {
        given()
                .queryParam("completed", true)
                .when()
                .get("/api/todos")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("data", notNullValue());
    }

    @Test
    @Order(10)
    void testGetTodosByPriority() {
        given()
                .queryParam("priority", "MEDIUM")
                .when()
                .get("/api/todos")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("data", notNullValue());
    }

    @Test
    @Order(11)
    void testDeleteTodo() {
        given()
                .pathParam("id", createdTodoId)
                .when()
                .delete("/api/todos/{id}")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("data", is("TODO删除成功"));
    }

    @Test
    @Order(12)
    void testDeleteTodo_NotFound() {
        given()
                .pathParam("id", 99999)
                .when()
                .delete("/api/todos/{id}")
                .then()
                .statusCode(404)
                .body("success", is(false));
    }

    @Test
    void testCreateTodo_InvalidData() {
        TodoCreateRequest invalidRequest = TodoCreateRequest.builder()
                .title("") // 空标题应该验证失败
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(invalidRequest)
                .when()
                .post("/api/todos")
                .then()
                .statusCode(400);
    }

    @Test
    void testUpdateTodo_InvalidData() {
        TodoUpdateRequest invalidRequest = TodoUpdateRequest.builder()
                .title("") // 空标题应该验证失败
                .build();

        given()
                .contentType(ContentType.JSON)
                .pathParam("id", 1)
                .body(invalidRequest)
                .when()
                .put("/api/todos/{id}")
                .then()
                .statusCode(400);
    }
}