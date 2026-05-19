package com.fashion.order.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订阅响应DTO
 * 返回用户订阅的详细信息
 *
 * @author Fashion Team
 */
@Data
@Builder
@Schema(description = "订阅响应")
public class SubscriptionResponse {

    /**
     * 订阅ID
     */
    @Schema(description = "订阅ID")
    private Long id;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;

    /**
     * 订阅方案
     */
    @Schema(description = "订阅方案")
    private String plan;

    /**
     * 方案名称
     */
    @Schema(description = "方案名称")
    private String planName;

    /**
     * 订阅状态
     */
    @Schema(description = "订阅状态")
    private String status;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述")
    private String statusDescription;

    /**
     * 是否在试用期内
     */
    @Schema(description = "是否在试用期内")
    private Boolean isTrial;

    /**
     * 试用结束时间
     */
    @Schema(description = "试用结束时间")
    private LocalDateTime trialEndTime;

    /**
     * 本期开始时间
     */
    @Schema(description = "本期开始时间")
    private LocalDateTime currentPeriodStart;

    /**
     * 本期结束时间
     */
    @Schema(description = "本期结束时间")
    private LocalDateTime currentPeriodEnd;

    /**
     * 是否到期取消
     */
    @Schema(description = "是否到期取消")
    private Boolean cancelAtPeriodEnd;

    /**
     * 取消时间
     */
    @Schema(description = "取消时间")
    private LocalDateTime canceledTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 剩余分析次数（仅Free方案）
     */
    @Schema(description = "剩余分析次数")
    private Integer remainingAnalyses;
}