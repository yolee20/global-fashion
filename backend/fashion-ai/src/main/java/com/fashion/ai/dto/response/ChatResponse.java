package com.fashion.ai.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 聊天响应DTO
 * 返回AI对话的回复
 *
 * @author Fashion Team
 */
@Data
@Builder
@Schema(description = "聊天响应")
public class ChatResponse {

    /**
     * AI回复内容
     */
    @Schema(description = "AI回复内容")
    private String message;

    /**
     * 对话ID（用于连续对话）
     */
    @Schema(description = "对话ID")
    private String conversationId;

    /**
     * 消息ID
     */
    @Schema(description = "消息ID")
    private String messageId;

    /**
     * 建议回复（可选）
     */
    @Schema(description = "建议回复")
    private java.util.List<String> suggestedReplies;
}