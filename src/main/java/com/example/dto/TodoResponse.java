package com.example.dto;

import com.example.entity.Todo;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * TODO响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "TodoResponse", description = "TODO任务的响应数据")
public class TodoResponse {
    
    /**
     * 主键ID
     */
    @Schema(description = "TODO任务的唯一标识符", example = "1", required = true)
    private Long id;
    
    /**
     * 标题
     */
    @Schema(description = "TODO任务的标题", example = "完成项目文档", required = true, maxLength = 200)
    private String title;
    
    /**
     * 描述
     */
    @Schema(description = "TODO任务的详细描述", example = "编写项目的API文档和用户手册", required = false)
    private String description;
    
    /**
     * 是否完成
     */
    @Schema(description = "TODO任务是否已完成", example = "false", required = true)
    private Boolean completed;
    
    /**
     * 优先级
     */
    @Schema(description = "TODO任务的优先级", example = "HIGH", required = true, 
            enumeration = {"LOW", "MEDIUM", "HIGH"})
    private Todo.Priority priority;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "TODO任务的创建时间", example = "2024-01-15 10:30:00", required = true, 
            format = "date-time", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "TODO任务的最后更新时间", example = "2024-01-15 14:20:00", required = true, 
            format = "date-time", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}