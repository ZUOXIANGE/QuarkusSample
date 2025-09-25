package com.example.dto;

import com.example.entity.Todo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * TODO创建请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "TodoCreateRequest", description = "创建TODO任务的请求参数")
public class TodoCreateRequest {
    
    /**
     * 标题
     */
    @NotBlank(message = "标题不能为空")
    @Schema(description = "TODO任务的标题", example = "完成项目文档", required = true, maxLength = 200)
    private String title;
    
    /**
     * 描述
     */
    @Schema(description = "TODO任务的详细描述", example = "编写项目的API文档和用户手册", required = false)
    private String description;
    
    /**
     * 优先级
     */
    @NotNull(message = "优先级不能为空")
    @Schema(description = "TODO任务的优先级", example = "HIGH", required = true, 
            enumeration = {"LOW", "MEDIUM", "HIGH"})
    private Todo.Priority priority;
}