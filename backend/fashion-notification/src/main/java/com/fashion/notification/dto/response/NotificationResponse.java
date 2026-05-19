package com.fashion.notification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知响应DTO
 * 返回通知的详细信息
 *
 * @author Fashion Team
 */
@Data
@Builder
@Schema(description = "通知响应")
public class NotificationResponse {

    /**
     * 通知ID
     */
    @Schema(description = "通知ID")
    private Long id;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;

    /**
     * 通知类型
     */
    @Schema(description = "通知类型")
    private String type;

    /**
     * 通知标题
     */
    @Schema(description = "通知标题")
    private String title;

    /**
     * 通知内容
     */
    @Schema(description = "通知内容")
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
     * 是否已读
     */
    @Schema(description = "是否已读")
    private Boolean isRead;

    /**
     * 阅读时间
     */
    @Schema(description = "阅读时间")
    private LocalDateTime readTime;

    /**
     * 通知渠道
     */
    @Schema(description = "通知渠道")
    private String channel;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}