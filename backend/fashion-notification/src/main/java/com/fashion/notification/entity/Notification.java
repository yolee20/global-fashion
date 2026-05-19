package com.fashion.notification.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知实体类
 * 存储用户的通知消息
 *
 * @author Fashion Team
 */
@Data
@TableName("notifications")
public class Notification {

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
     * 通知类型：subscription（订阅通知）/payment（支付通知）/quiz（Quiz通知）/system（系统通知）/promotion（推广通知）
     */
    private String type;

    /**
     * 通知标题
     */
    private String title;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 关联资源类型
     */
    private String resourceType;

    /**
     * 关联资源ID
     */
    private Long resourceId;

    /**
     * 跳转链接（可选）
     */
    private String linkUrl;

    /**
     * 是否已读：0-未读，1-已读
     */
    private Integer isRead;

    /**
     * 阅读时间
     */
    private LocalDateTime readTime;

    /**
     * 通知渠道：in_app（站内消息）/email（邮件）/push（推送）
     */
    private String channel;

    /**
     * 发送状态：pending（待发送）/sent（已发送）/failed（发送失败）
     */
    private String status;

    /**
     * 发送失败原因
     */
    private String failureReason;

    /**
     * 发送时间
     */
    private LocalDateTime sentTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 是否删除：0-未删除，1-已删除
     */
    private Integer isDelete;
}