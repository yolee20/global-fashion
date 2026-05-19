package com.fashion.notification.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 批量发送通知请求DTO
 * 用于批量发送通知
 *
 * @author Fashion Team
 */
@Data
@Schema(description = "批量发送通知请求")
public class BatchSendNotificationRequest {

    /**
     * 用户ID列表
     */
    @Schema(description = "用户ID列表")
    private java.util.List<Long> userIds;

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
     * 通知渠道
     */
    @Schema(description = "通知渠道")
    private String channels;

    /**
     * 跳转链接
     */
    @Schema(description = "跳转链接")
    private String linkUrl;
}