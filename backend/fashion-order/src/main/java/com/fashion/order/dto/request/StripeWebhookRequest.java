package com.fashion.order.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Stripe Webhook回调请求DTO
 * 用于处理Stripe支付回调
 *
 * @author Fashion Team
 */
@Data
@Schema(description = "Stripe Webhook回调请求")
public class StripeWebhookRequest {

    /**
     * Stripe事件类型
     */
    @NotBlank(message = "事件类型不能为空")
    @Schema(description = "Stripe事件类型")
    private String type;

    /**
     * Stripe事件ID
     */
    @NotBlank(message = "事件ID不能为空")
    @Schema(description = "Stripe事件ID")
    private String eventId;

    /**
     * 原始事件数据（JSON字符串）
     */
    @Schema(description = "原始事件数据")
    private String rawData;
}