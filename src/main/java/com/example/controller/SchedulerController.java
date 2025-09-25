package com.example.controller;

import com.example.common.ApiResponse;
import com.example.scheduler.TodoCleanupScheduler;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 定时任务管理控制器
 */
@Path("/api/scheduler")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "定时任务管理", description = "定时任务的手动触发和统计信息查询")
public class SchedulerController {
    
    private static final Logger logger = LoggerFactory.getLogger(SchedulerController.class);
    
    @Inject
    TodoCleanupScheduler todoCleanupScheduler;
    
    /**
     * 手动触发TODO清理任务
     */
    @POST
    @Path("/cleanup/trigger")
    @Operation(summary = "手动触发清理任务", description = "立即执行TODO清理任务，清理30天前的已完成TODO")
    @APIResponses(value = {
        @APIResponse(responseCode = "200", description = "清理任务执行成功",
            content = @Content(schema = @Schema(implementation = com.example.common.ApiResponse.class))),
        @APIResponse(responseCode = "500", description = "清理任务执行失败")
    })
    public ApiResponse<String> triggerCleanup() {
        logger.info("手动触发TODO清理任务");
        
        try {
            todoCleanupScheduler.cleanupCompletedTodos();
            return ApiResponse.success("清理任务已执行");
        } catch (Exception e) {
            logger.error("手动触发清理任务失败", e);
            return ApiResponse.error(500, "清理任务执行失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取清理统计信息
     */
    @GET
    @Path("/cleanup/stats")
    @Operation(summary = "获取清理统计信息", description = "获取TODO清理任务的统计信息，包括总数、已完成数和待清理数")
    @APIResponses(value = {
        @APIResponse(responseCode = "200", description = "成功获取统计信息",
            content = @Content(schema = @Schema(implementation = com.example.common.ApiResponse.class))),
        @APIResponse(responseCode = "500", description = "获取统计信息失败")
    })
    public ApiResponse<TodoCleanupScheduler.CleanupStats> getCleanupStats() {
        logger.debug("获取清理统计信息");
        
        try {
            TodoCleanupScheduler.CleanupStats stats = todoCleanupScheduler.getCleanupStats();
            return ApiResponse.success(stats);
        } catch (Exception e) {
            logger.error("获取清理统计信息失败", e);
            return ApiResponse.error(500, "获取统计信息失败: " + e.getMessage());
        }
    }
}