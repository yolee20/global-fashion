package com.fashion.ai.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 聊天请求DTO
 * 用于与AI进行时尚相关的对话
 *
 * @author Fashion Team
 */
@Data
@Schema(description = "聊天请求")
public class ChatRequest {

    /**
     * 用户消息
     */
    @NotBlank(message = "消息内容不能为空")
    @Schema(description = "用户消息", example = "我适合穿什么颜色的衣服？")
    private String message;

    /**
     * 对话历史ID（用于连续对话）
     */
    @Schema(description = "对话历史ID")
    private String conversationId;

    /**
     * 上下文物料图片URL列表
     */
    @Schema(description = "上下文物料图片URL列表")
    private List<String> imageUrls;
}