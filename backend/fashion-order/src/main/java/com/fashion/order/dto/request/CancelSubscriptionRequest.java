package com.fashion.order.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 取消订阅请求DTO
 * 用于取消当前订阅
 *
 * @author Fashion Team
 */
@Data
@Schema(description = "取消订阅请求")
public class CancelSubscriptionRequest {

    /**
     * 取消原因
     */
    @Schema(description = "取消原因", example = "价格太高")
    private String reason;

    /**
     * 是否立即取消（false表示到期取消）
     */
    @Schema(description = "是否立即取消", example = "false")
    private Boolean cancelImmediately;

    /**
     * 反馈评分（1-5）
     */
    @Schema(description = "反馈评分", example = "4")
    private Integer feedbackRating;
}