package com.fashion.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订阅实体类
 * 存储用户的订阅信息
 *
 * @author Fashion Team
 */
@Data
@TableName("subscriptions")
public class Subscription {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * Stripe订阅ID
     */
    private String stripeSubscriptionId;

    /**
     * Stripe客户ID
     */
    private String stripeCustomerId;

    /**
     * 订阅方案：free（免费）/premium_monthly（月度付费）/premium_yearly（年度付费）
     */
    private String plan;

    /**
     * 订阅状态：trialing（试用中）/active（激活）/past_due（逾期）/canceled（已取消）
     */
    private String status;

    /**
     * 试用结束时间
     */
    private LocalDateTime trialEndTime;

    /**
     * 本期开始时间
     */
    private LocalDateTime currentPeriodStart;

    /**
     * 本期结束时间
     */
    private LocalDateTime currentPeriodEnd;

    /**
     * 取消时间
     */
    private LocalDateTime canceledTime;

    /**
     * 是否到期取消：0-否，1-是
     */
    private Integer cancelAtPeriodEnd;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 是否删除：0-未删除，1-已删除
     */
    private Integer isDelete;
}