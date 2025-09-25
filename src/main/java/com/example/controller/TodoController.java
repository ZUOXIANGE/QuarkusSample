package com.example.controller;

import com.example.common.ApiResponse;
import com.example.dto.TodoCreateRequest;
import com.example.dto.TodoResponse;
import com.example.dto.TodoUpdateRequest;
import com.example.entity.Todo;
import com.example.service.TodoService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;
import java.util.Optional;

/**
 * TODO REST API控制器
 */
@Path("/api/todos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "TODO管理", description = "TODO任务的增删改查操作")
public class TodoController {

    @Inject
    TodoService todoService;

    /**
     * 获取所有TODO
     */
    @GET
    @Operation(summary = "获取TODO列表", description = "获取所有TODO任务，支持按完成状态和优先级筛选")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "成功获取TODO列表",
                    content = @Content(schema = @Schema(implementation = com.example.common.ApiResponse.class)))
    })
    public ApiResponse<List<TodoResponse>> getAllTodos(
            @Parameter(description = "按完成状态筛选") @QueryParam("completed") Boolean completed,
            @Parameter(description = "按优先级筛选") @QueryParam("priority") Todo.Priority priority) {
        List<TodoResponse> todos;

        if (completed != null) {
            todos = todoService.getTodosByCompleted(completed);
        } else if (priority != null) {
            todos = todoService.getTodosByPriority(priority);
        } else {
            todos = todoService.getAllTodos();
        }

        return ApiResponse.success(todos);
    }

    /**
     * 根据ID获取TODO
     */
    @GET
    @Path("/{id}")
    @Operation(summary = "根据ID获取TODO", description = "根据指定的ID获取单个TODO项目")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "成功获取TODO",
                    content = @Content(schema = @Schema(implementation = com.example.common.ApiResponse.class))),
            @APIResponse(responseCode = "404", description = "TODO不存在")
    })
    public ApiResponse<TodoResponse> getTodoById(@Parameter(description = "TODO的唯一标识符") @PathParam("id") Long id) {
        Optional<TodoResponse> todo = todoService.getTodoById(id);

        if (todo.isPresent()) {
            return ApiResponse.success(todo.get());
        } else {
            return ApiResponse.notFound();
        }
    }

    /**
     * 创建新的TODO
     */
    @POST
    @Operation(summary = "创建新TODO", description = "创建一个新的TODO项目")
    @APIResponses(value = {
            @APIResponse(responseCode = "201", description = "TODO创建成功",
                    content = @Content(schema = @Schema(implementation = com.example.common.ApiResponse.class))),
            @APIResponse(responseCode = "400", description = "请求参数无效")
    })
    public ApiResponse<TodoResponse> createTodo(@Valid TodoCreateRequest request) {
        TodoResponse todo = todoService.createTodo(request);
        return ApiResponse.success("TODO创建成功", todo);
    }

    /**
     * 更新TODO
     */
    @PUT
    @Path("/{id}")
    @Operation(summary = "更新TODO", description = "更新指定ID的TODO项目")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "TODO更新成功",
                    content = @Content(schema = @Schema(implementation = com.example.common.ApiResponse.class))),
            @APIResponse(responseCode = "404", description = "TODO不存在"),
            @APIResponse(responseCode = "400", description = "请求参数无效")
    })
    public ApiResponse<TodoResponse> updateTodo(
            @Parameter(description = "TODO的唯一标识符") @PathParam("id") Long id,
            @Valid TodoUpdateRequest request) {
        Optional<TodoResponse> updatedTodo = todoService.updateTodo(id, request);

        if (updatedTodo.isPresent()) {
            return ApiResponse.success("TODO更新成功", updatedTodo.get());
        } else {
            return ApiResponse.notFound();
        }
    }

    /**
     * 删除TODO
     */
    @DELETE
    @Path("/{id}")
    @Operation(summary = "删除TODO", description = "删除指定ID的TODO任务")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "成功删除TODO"),
            @APIResponse(responseCode = "404", description = "TODO不存在")
    })
    public ApiResponse<String> deleteTodo(@Parameter(description = "TODO的唯一标识符") @PathParam("id") Long id) {
        boolean deleted = todoService.deleteTodo(id);

        if (deleted) {
            return ApiResponse.success("TODO删除成功");
        } else {
            return ApiResponse.notFound();
        }
    }

    /**
     * 标记TODO为已完成
     */
    @PUT
    @Path("/{id}/complete")
    @Operation(summary = "标记TODO为已完成", description = "将指定ID的TODO标记为已完成状态")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "TODO标记完成成功",
                    content = @Content(schema = @Schema(implementation = com.example.common.ApiResponse.class))),
            @APIResponse(responseCode = "404", description = "TODO不存在")
    })
    public ApiResponse<TodoResponse> markTodoAsCompleted(@Parameter(description = "TODO的唯一标识符") @PathParam("id") Long id) {
        Optional<TodoResponse> completedTodo = todoService.markTodoAsCompleted(id);

        if (completedTodo.isPresent()) {
            return ApiResponse.success("TODO标记完成", completedTodo.get());
        } else {
            return ApiResponse.notFound();
        }
    }
}