package com.example.dto;

import com.example.entity.Todo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * TODO更新请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "TodoUpdateRequest", description = "更新TODO任务的请求参数")
public class TodoUpdateRequest {
    
    /**
     * 标题
     */
    @Schema(description = "TODO任务的标题", example = "更新后的项目文档", required = false, maxLength = 200)
    private String title;
    
    /**
     * 描述
     */
    @Schema(description = "TODO任务的详细描述", example = "更新项目的API文档和用户手册内容", required = false)
    private String description;
    
    /**
     * 是否完成
     */
    @Schema(description = "TODO任务是否已完成", example = "true", required = false)
    private Boolean completed;
    
    /**
     * 优先级
     */
    @Schema(description = "TODO任务的优先级", example = "MEDIUM", required = false, 
            enumeration = {"LOW", "MEDIUM", "HIGH"})
    private Todo.Priority priority;
}