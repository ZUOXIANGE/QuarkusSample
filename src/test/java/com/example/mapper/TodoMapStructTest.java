package com.example.mapper;

import com.example.dto.TodoCreateRequest;
import com.example.dto.TodoResponse;
import com.example.dto.TodoUpdateRequest;
import com.example.entity.Todo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TodoMapStruct单元测试
 */
class TodoMapStructTest {

    private Todo sampleTodo;
    private TodoCreateRequest createRequest;
    private TodoUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        // 创建测试数据
        sampleTodo = Todo.builder()
                .title("测试任务")
                .description("这是一个测试任务")
                .completed(false)
                .priority(Todo.Priority.MEDIUM)
                .build();
        sampleTodo.id = 1L;

        createRequest = TodoCreateRequest.builder()
                .title("新任务")
                .description("新任务描述")
                .priority(Todo.Priority.HIGH)
                .build();

        updateRequest = TodoUpdateRequest.builder()
                .title("更新任务")
                .description("更新任务描述")
                .priority(Todo.Priority.LOW)
                .build();
    }

    @Test
    void testToEntity() {
        // When
        Todo result = TodoMapStruct.INSTANCE.toEntity(createRequest);

        // Then
        assertNotNull(result);
        assertEquals(createRequest.getTitle(), result.title);
        assertEquals(createRequest.getDescription(), result.description);
        assertEquals(createRequest.getPriority(), result.getPriority());
        // completed字段可能为null，需要检查
        if (result.completed != null) {
            assertFalse(result.completed);
        }
        assertNull(result.id); // ID应该为null，由数据库生成
    }

    @Test
    void testToEntity_NullRequest() {
        // When
        Todo result = TodoMapStruct.INSTANCE.toEntity(null);

        // Then
        assertNull(result);
    }

    @Test
    void testToResponse() {
        // When
        TodoResponse result = TodoMapStruct.INSTANCE.toResponse(sampleTodo);

        // Then
        assertNotNull(result);
        assertEquals(sampleTodo.id, result.getId());
        assertEquals(sampleTodo.title, result.getTitle());
        assertEquals(sampleTodo.description, result.getDescription());
        assertEquals(sampleTodo.completed, result.getCompleted());
        assertEquals(sampleTodo.getPriority(), result.getPriority());
        assertEquals(sampleTodo.getCreatedAt(), result.getCreatedAt());
        assertEquals(sampleTodo.getUpdatedAt(), result.getUpdatedAt());
    }

    @Test
    void testToResponse_NullEntity() {
        // When
        TodoResponse result = TodoMapStruct.INSTANCE.toResponse(null);

        // Then
        assertNull(result);
    }

    @Test
    void testToResponseList() {
        // Given
        Todo todo2 = Todo.builder()
                .title("第二个任务")
                .description("第二个任务描述")
                .completed(true)
                .priority(Todo.Priority.LOW)
                .build();
        todo2.id = 2L;

        List<Todo> todoList = Arrays.asList(sampleTodo, todo2);

        // When
        List<TodoResponse> result = TodoMapStruct.INSTANCE.toResponseList(todoList);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        
        // 验证第一个元素
        TodoResponse first = result.get(0);
        assertEquals(sampleTodo.id, first.getId());
        assertEquals(sampleTodo.title, first.getTitle());
        assertEquals(sampleTodo.completed, first.getCompleted());
        
        // 验证第二个元素
        TodoResponse second = result.get(1);
        assertEquals(todo2.id, second.getId());
        assertEquals(todo2.title, second.getTitle());
        assertEquals(todo2.completed, second.getCompleted());
    }

    @Test
    void testToResponseList_EmptyList() {
        // When
        List<TodoResponse> result = TodoMapStruct.INSTANCE.toResponseList(Arrays.asList());

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testToResponseList_NullList() {
        // When
        List<TodoResponse> result = TodoMapStruct.INSTANCE.toResponseList(null);

        // Then
        assertNull(result);
    }

    @Test
    void testUpdateEntity() {
        // Given
        Todo targetTodo = Todo.builder()
                .title("原始标题")
                .description("原始描述")
                .priority(Todo.Priority.MEDIUM)
                .build();
        targetTodo.id = 1L;

        // When
        TodoMapStruct.INSTANCE.updateEntity(targetTodo, updateRequest);

        // Then
        assertEquals(updateRequest.getTitle(), targetTodo.title);
        assertEquals(updateRequest.getDescription(), targetTodo.description);
        assertEquals(updateRequest.getPriority(), targetTodo.getPriority());
    }

    @Test
    void testUpdateEntity_PartialUpdate() {
        // Given
        Todo targetTodo = Todo.builder()
                .title("原始标题")
                .description("原始描述")
                .priority(Todo.Priority.MEDIUM)
                .build();
        targetTodo.id = 1L;

        TodoUpdateRequest partialRequest = TodoUpdateRequest.builder()
                .title("更新标题")
                // 不设置description和priority
                .build();

        String originalDescription = targetTodo.description;
        Todo.Priority originalPriority = targetTodo.getPriority();

        // When
        TodoMapStruct.INSTANCE.updateEntity(targetTodo, partialRequest);

        // Then
        assertEquals(partialRequest.getTitle(), targetTodo.title);
        assertEquals(originalDescription, targetTodo.description); // 应该保持不变
        assertEquals(originalPriority, targetTodo.getPriority()); // 应该保持不变
    }

    @Test
    void testUpdateEntity_NullRequest() {
        // Given
        Todo targetTodo = Todo.builder()
                .title("原始标题")
                .description("原始描述")
                .priority(Todo.Priority.MEDIUM)
                .build();
        targetTodo.id = 1L;

        String originalTitle = targetTodo.title;
        String originalDescription = targetTodo.description;
        Todo.Priority originalPriority = targetTodo.getPriority();

        // When
        TodoMapStruct.INSTANCE.updateEntity(targetTodo, null);

        // Then - 所有字段应该保持不变
        assertEquals(originalTitle, targetTodo.title);
        assertEquals(originalDescription, targetTodo.description);
        assertEquals(originalPriority, targetTodo.getPriority());
    }

    @Test
    void testCreateRequestWithMinimalData() {
        // Given
        TodoCreateRequest minimalRequest = TodoCreateRequest.builder()
                .title("最小数据任务")
                // 不设置description和priority
                .build();

        // When
        Todo result = TodoMapStruct.INSTANCE.toEntity(minimalRequest);

        // Then
        assertNotNull(result);
        assertEquals("最小数据任务", result.title);
        assertNull(result.description);
        assertNull(result.getPriority());
    }
}