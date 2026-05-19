package com.fashion.order.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创建订阅请求DTO
 * 用于创建新的订阅
 *
 * @author Fashion Team
 */
@Data
@Schema(description = "创建订阅请求")
public class CreateSubscriptionRequest {

    /**
     * 订阅方案：premium_monthly（月度）/premium_yearly（年度）
     */
    @NotBlank(message = "订阅方案不能为空")
    @Schema(description = "订阅方案", example = "premium_monthly")
    private String plan;

    /**
     * 支付方式：stripe（Stripe支付）/apple（Apple Pay）/google（Google Pay）
     */
    @Schema(description = "支付方式", example = "stripe")
    private String paymentMethod;

    /**
     * 优惠码（可选）
     */
    @Schema(description = "优惠码")
    private String couponCode;

    /**
     * Stripe支付令牌（用于直接支付）
     */
    @Schema(description = "Stripe支付令牌")
    private String paymentToken;
}