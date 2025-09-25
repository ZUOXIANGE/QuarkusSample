package com.example.service;

import com.example.dto.TodoCreateRequest;
import com.example.dto.TodoResponse;
import com.example.dto.TodoUpdateRequest;
import com.example.entity.Todo;
import com.example.mapper.TodoMapStruct;
import com.example.repository.TodoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * TODO业务逻辑服务
 */
@ApplicationScoped
@Transactional
public class TodoService {
    
    @Inject
    TodoRepository todoRepository;
    
    /**
     * 获取所有TODO
     */
    public List<TodoResponse> getAllTodos() {
        List<Todo> todos = todoRepository.listAll();
        return TodoMapStruct.INSTANCE.toResponseList(todos);
    }
    
    /**
     * 根据ID获取TODO
     */
    public Optional<TodoResponse> getTodoById(Long id) {
        Todo todo = todoRepository.findById(id);
        return Optional.ofNullable(todo)
                .map(TodoMapStruct.INSTANCE::toResponse);
    }
    
    /**
     * 创建TODO
     */
    public TodoResponse createTodo(TodoCreateRequest request) {
        Todo todo = TodoMapStruct.INSTANCE.toEntity(request);
        todoRepository.persist(todo);
        return TodoMapStruct.INSTANCE.toResponse(todo);
    }
    
    /**
     * 更新TODO
     */
    public Optional<TodoResponse> updateTodo(Long id, TodoUpdateRequest request) {
        Todo existingTodo = todoRepository.findById(id);
        if (existingTodo == null) {
            return Optional.empty();
        }
        
        TodoMapStruct.INSTANCE.updateEntity(existingTodo, request);
        todoRepository.persist(existingTodo);
        return Optional.of(TodoMapStruct.INSTANCE.toResponse(existingTodo));
    }
    
    /**
     * 删除TODO
     */
    public boolean deleteTodo(Long id) {
        return todoRepository.deleteById(id);
    }
    
    /**
     * 根据完成状态查询TODO
     */
    public List<TodoResponse> getTodosByCompleted(Boolean completed) {
        List<Todo> todos = todoRepository.findByCompleted(completed);
        return TodoMapStruct.INSTANCE.toResponseList(todos);
    }
    
    /**
     * 根据优先级查询TODO
     */
    public List<TodoResponse> getTodosByPriority(Todo.Priority priority) {
        List<Todo> todos = todoRepository.findByPriority(priority);
        return TodoMapStruct.INSTANCE.toResponseList(todos);
    }
    
    /**
     * 标记TODO为完成
     */
    public Optional<TodoResponse> markTodoAsCompleted(Long id) {
        Todo todo = todoRepository.findById(id);
        if (todo == null) {
            return Optional.empty();
        }
        
        todo.completed = !todo.completed;
        todoRepository.persist(todo);
        return Optional.of(TodoMapStruct.INSTANCE.toResponse(todo));
    }
}