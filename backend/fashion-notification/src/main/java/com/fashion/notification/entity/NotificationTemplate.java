package com.fashion.notification.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知模板实体类
 * 存储通知消息模板
 *
 * @author Fashion Team
 */
@Data
@TableName("notification_templates")
public class NotificationTemplate {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 模板编码
     */
    private String templateCode;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 通知类型
     */
    private String type;

    /**
     * 通知渠道
     */
    private String channel;

    /**
     * 邮件主题（邮件类型时使用）
     */
    private String subject;

    /**
     * 模板内容
     */
    private String content;

    /**
     * 模板变量（JSON格式）
     */
    private String variables;

    /**
     * 是否启用
     */
    private Integer enabled;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}