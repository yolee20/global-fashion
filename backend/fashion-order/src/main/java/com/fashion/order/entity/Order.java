package com.fashion.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 * 存储用户生成的订单信息
 *
 * @author Fashion Team
 */
@Data
@TableName("orders")
public class Order {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 订单类型：subscription（订阅）/analysis（分析）/other（其他）
     */
    private String orderType;

    /**
     * 关联ID（如订阅ID或分析ID）
     */
    private Long relatedId;

    /**
     * 金额（分）
     */
    private Integer amount;

    /**
     * 实际支付金额（分）
     */
    private Integer paidAmount;

    /**
     * 货币
     */
    private String currency;

    /**
     * 订单状态：pending（待支付）/paid（已支付）/completed（已完成）/closed（已关闭）/refunded（已退款）
     */
    private String status;

    /**
     * 支付方式：stripe（Stripe支付）/apple（Apple Pay）/google（Google Pay）
     */
    private String paymentMethod;

    /**
     * Stripe会话ID
     */
    private String stripeSessionId;

    /**
     * 支付时间
     */
    private LocalDateTime paidTime;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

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