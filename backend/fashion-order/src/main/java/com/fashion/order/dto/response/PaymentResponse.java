package com.fashion.order.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 支付响应DTO
 * 返回支付结果的详细信息
 *
 * @author Fashion Team
 */
@Data
@Builder
@Schema(description = "支付响应")
public class PaymentResponse {

    /**
     * 支付ID
     */
    @Schema(description = "支付ID")
    private Long id;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;

    /**
     * 订阅ID
     */
    @Schema(description = "订阅ID")
    private Long subscriptionId;

    /**
     * 支付类型
     */
    @Schema(description = "支付类型")
    private String paymentType;

    /**
     * 订阅方案
     */
    @Schema(description = "订阅方案")
    private String plan;

    /**
     * 金额
     */
    @Schema(description = "金额")
    private Integer amount;

    /**
     * 金额显示
     */
    @Schema(description = "金额显示")
    private String amountDisplay;

    /**
     * 货币
     */
    @Schema(description = "货币")
    private String currency;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private String status;

    /**
     * 失败原因
     */
    @Schema(description = "失败原因")
    private String failureMessage;

    /**
     * 支付成功时间
     */
    @Schema(description = "支付成功时间")
    private LocalDateTime paidTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * Stripe支付URL（用于跳转支付）
     */
    @Schema(description = "Stripe支付URL")
    private String stripePaymentUrl;

    /**
     * Stripe会话ID
     */
    @Schema(description = "Stripe会话ID")
    private String stripeSessionId;
}