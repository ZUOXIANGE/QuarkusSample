package com.example.mapper;

import com.example.dto.TodoCreateRequest;
import com.example.dto.TodoResponse;
import com.example.dto.TodoUpdateRequest;
import com.example.entity.Todo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * TODO实体与DTO转换映射器
 */
@Mapper(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TodoMapStruct {
    
    TodoMapStruct INSTANCE = Mappers.getMapper(TodoMapStruct.class);
    
    /**
     * 创建请求DTO转实体
     */
    @Mapping(target = "completed", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Todo toEntity(TodoCreateRequest request);
    
    /**
     * 实体转响应DTO
     */
    TodoResponse toResponse(Todo todo);
    
    /**
     * 实体列表转响应DTO列表
     */
    List<TodoResponse> toResponseList(List<Todo> todos);
    
    /**
     * 更新请求DTO更新实体
     */
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "id", ignore = true)
    void updateEntity(@MappingTarget Todo todo, TodoUpdateRequest request);
}