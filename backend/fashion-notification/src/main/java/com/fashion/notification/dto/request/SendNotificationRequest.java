package com.fashion.notification.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * 发送通知请求DTO
 * 用于发送通知消息
 *
 * @author Fashion Team
 */
@Data
@Schema(description = "发送通知请求")
public class SendNotificationRequest {

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", example = "1")
    private Long userId;

    /**
     * 通知类型
     */
    @NotBlank(message = "通知类型不能为空")
    @Schema(description = "通知类型", example = "subscription")
    private String type;

    /**
     * 通知标题
     */
    @NotBlank(message = "通知标题不能为空")
    @Schema(description = "通知标题", example = "订阅成功")
    private String title;

    /**
     * 通知内容
     */
    @NotBlank(message = "通知内容不能为空")
    @Schema(description = "通知内容", example = "您的订阅已成功激活")
    private String content;

    /**
     * 关联资源类型
     */
    @Schema(description = "关联资源类型")
    private String resourceType;

    /**
     * 关联资源ID
     */
    @Schema(description = "关联资源ID")
    private Long resourceId;

    /**
     * 跳转链接
     */
    @Schema(description = "跳转链接")
    private String linkUrl;

    /**
     * 通知渠道：in_app/email/push（多个用逗号分隔）
     */
    @Schema(description = "通知渠道", example = "in_app,email")
    private String channels;

    /**
     * 模板变量（用于模板消息）
     */
    @Schema(description = "模板变量")
    private Map<String, String> variables;
}