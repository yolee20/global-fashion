package com.fashion.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 支付历史实体类
 * 存储用户的支付记录
 *
 * @author Fashion Team
 */
@Data
@TableName("payment_history")
public class PaymentHistory {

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
     * 订阅ID
     */
    private Long subscriptionId;

    /**
     * Stripe支付意向ID
     */
    private String stripePaymentIntentId;

    /**
     * Stripe Charge ID
     */
    private String stripeChargeId;

    /**
     * 支付类型：subscription（订阅）/single（单次）/refund（退款）
     */
    private String paymentType;

    /**
     * 订阅方案
     */
    private String plan;

    /**
     * 金额（分）
     */
    private Integer amount;

    /**
     * 货币
     */
    private String currency;

    /**
     * 状态：pending（待处理）/succeeded（成功）/failed（失败）/refunded（已退款）
     */
    private String status;

    /**
     * 失败原因
     */
    private String failureMessage;

    /**
     * 退款金额（分）
     */
    private Integer refundedAmount;

    /**
     * 支付成功时间
     */
    private LocalDateTime paidTime;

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