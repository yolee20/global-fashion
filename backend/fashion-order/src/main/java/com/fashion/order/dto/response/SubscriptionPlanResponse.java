package com.fashion.order.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订阅方案响应DTO
 * 返回订阅方案的详细信息
 *
 * @author Fashion Team
 */
@Data
@Builder
@Schema(description = "订阅方案响应")
public class SubscriptionPlanResponse {

    /**
     * 方案标识
     */
    @Schema(description = "方案标识")
    private String planId;

    /**
     * 方案名称
     */
    @Schema(description = "方案名称")
    private String name;

    /**
     * 价格（分）
     */
    @Schema(description = "价格（分）")
    private Integer price;

    /**
     * 价格显示字符串
     */
    @Schema(description = "价格显示")
    private String priceDisplay;

    /**
     * 货币
     */
    @Schema(description = "货币")
    private String currency;

    /**
     * 周期：month（每月）/year（每年）
     */
    @Schema(description = "周期")
    private String interval;

    /**
     * 功能列表
     */
    @Schema(description = "功能列表")
    private List<String> features;

    /**
     * 是否推荐
     */
    @Schema(description = "是否推荐")
    private Boolean recommended;

    /**
     * 试用天数
     */
    @Schema(description = "试用天数")
    private Integer trialDays;

    /**
     * Stripe产品ID
     */
    @Schema(description = "Stripe产品ID")
    private String stripeProductId;

    /**
     * Stripe价格ID
     */
    @Schema(description = "Stripe价格ID")
    private String stripePriceId;
}