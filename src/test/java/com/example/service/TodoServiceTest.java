package com.example.service;

import com.example.dto.TodoCreateRequest;
import com.example.dto.TodoResponse;
import com.example.dto.TodoUpdateRequest;
import com.example.entity.Todo;
import com.example.repository.TodoRepository;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.mockito.InjectMock;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * TodoService单元测试
 */
@QuarkusTest
class TodoServiceTest {

    @Inject
    TodoService todoService;

    @InjectMock
    TodoRepository todoRepository;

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
    void testGetAllTodos() {
        // Given
        List<Todo> mockTodos = Arrays.asList(sampleTodo);
        when(todoRepository.listAll()).thenReturn(mockTodos);

        // When
        List<TodoResponse> result = todoService.getAllTodos();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(sampleTodo.title, result.get(0).getTitle());
        verify(todoRepository).listAll();
    }

    @Test
    void testGetTodoById_Found() {
        // Given
        when(todoRepository.findById(1L)).thenReturn(sampleTodo);

        // When
        Optional<TodoResponse> result = todoService.getTodoById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(sampleTodo.title, result.get().getTitle());
        verify(todoRepository).findById(1L);
    }

    @Test
    void testGetTodoById_NotFound() {
        // Given
        when(todoRepository.findById(999L)).thenReturn(null);

        // When
        Optional<TodoResponse> result = todoService.getTodoById(999L);

        // Then
        assertFalse(result.isPresent());
        verify(todoRepository).findById(999L);
    }

    @Test
    void testCreateTodo() {
        // Given
        Todo newTodo = com.example.mapper.TodoMapStruct.INSTANCE.toEntity(createRequest);
        newTodo.id = 2L;
        doNothing().when(todoRepository).persist(any(Todo.class));

        // When
        TodoResponse result = todoService.createTodo(createRequest);

        // Then
        assertNotNull(result);
        assertEquals(createRequest.getTitle(), result.getTitle());
        assertEquals(createRequest.getDescription(), result.getDescription());
        assertEquals(createRequest.getPriority(), result.getPriority());
        verify(todoRepository).persist(any(Todo.class));
    }

    @Test
    void testUpdateTodo_Found() {
        // Given
        when(todoRepository.findById(1L)).thenReturn(sampleTodo);
        doNothing().when(todoRepository).persist(any(Todo.class));

        // When
        Optional<TodoResponse> result = todoService.updateTodo(1L, updateRequest);

        // Then
        assertTrue(result.isPresent());
        verify(todoRepository).findById(1L);
        verify(todoRepository).persist(sampleTodo);
    }

    @Test
    void testUpdateTodo_NotFound() {
        // Given
        when(todoRepository.findById(999L)).thenReturn(null);

        // When
        Optional<TodoResponse> result = todoService.updateTodo(999L, updateRequest);

        // Then
        assertFalse(result.isPresent());
        verify(todoRepository).findById(999L);
        verify(todoRepository, never()).persist(any(Todo.class));
    }

    @Test
    void testDeleteTodo() {
        // Given
        when(todoRepository.deleteById(1L)).thenReturn(true);

        // When
        boolean result = todoService.deleteTodo(1L);

        // Then
        assertTrue(result);
        verify(todoRepository).deleteById(1L);
    }

    @Test
    void testDeleteTodo_NotFound() {
        // Given
        when(todoRepository.deleteById(999L)).thenReturn(false);

        // When
        boolean result = todoService.deleteTodo(999L);

        // Then
        assertFalse(result);
        verify(todoRepository).deleteById(999L);
    }

    @Test
    void testGetTodosByCompleted() {
        // Given
        List<Todo> completedTodos = Arrays.asList(sampleTodo);
        when(todoRepository.findByCompleted(true)).thenReturn(completedTodos);

        // When
        List<TodoResponse> result = todoService.getTodosByCompleted(true);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(todoRepository).findByCompleted(true);
    }

    @Test
    void testGetTodosByPriority() {
        // Given
        List<Todo> highPriorityTodos = Arrays.asList(sampleTodo);
        when(todoRepository.findByPriority(Todo.Priority.HIGH)).thenReturn(highPriorityTodos);

        // When
        List<TodoResponse> result = todoService.getTodosByPriority(Todo.Priority.HIGH);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(todoRepository).findByPriority(Todo.Priority.HIGH);
    }

    @Test
    void testMarkTodoAsCompleted_Found() {
        // Given
        when(todoRepository.findById(1L)).thenReturn(sampleTodo);
        doNothing().when(todoRepository).persist(any(Todo.class));

        // When
        Optional<TodoResponse> result = todoService.markTodoAsCompleted(1L);

        // Then
        assertTrue(result.isPresent());
        assertTrue(sampleTodo.completed); // 状态应该被切换
        verify(todoRepository).findById(1L);
        verify(todoRepository).persist(sampleTodo);
    }

    @Test
    void testMarkTodoAsCompleted_NotFound() {
        // Given
        when(todoRepository.findById(999L)).thenReturn(null);

        // When
        Optional<TodoResponse> result = todoService.markTodoAsCompleted(999L);

        // Then
        assertFalse(result.isPresent());
        verify(todoRepository).findById(999L);
        verify(todoRepository, never()).persist(any(Todo.class));
    }
}