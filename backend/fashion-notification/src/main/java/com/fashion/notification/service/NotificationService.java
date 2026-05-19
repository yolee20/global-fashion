package com.fashion.notification.service;

import com.fashion.notification.dto.request.BatchSendNotificationRequest;
import com.fashion.notification.dto.request.SendNotificationRequest;
import com.fashion.notification.dto.response.NotificationResponse;
import com.fashion.notification.dto.response.SendResultResponse;

import java.util.List;

/**
 * 通知服务接口
 * 定义通知发送、管理的核心业务方法
 *
 * @author Fashion Team
 */
public interface NotificationService {

    /**
     * 发送通知
     * 向指定用户发送通知消息
     *
     * @param request 发送通知请求
     * @return 发送结果
     */
    SendResultResponse sendNotification(SendNotificationRequest request);

    /**
     * 批量发送通知
     * 向多个用户发送相同的通知
     *
     * @param request 批量发送请求
     * @return 发送结果
     */
    SendResultResponse batchSendNotification(BatchSendNotificationRequest request);

    /**
     * 获取用户通知列表
     * 获取指定用户的通知历史
     *
     * @param userId 用户ID
     * @param page   页码
     * @param size   每页大小
     * @param type   通知类型（可选）
     * @param isRead 是否已读（可选）
     * @return 通知分页列表
     */
    Object getNotifications(Long userId, int page, int size, String type, Boolean isRead);

    /**
     * 获取未读通知数量
     * 获取用户未读通知的数量
     *
     * @param userId 用户ID
     * @return 未读通知数量
     */
    Integer getUnreadCount(Long userId);

    /**
     * 标记通知为已读
     * 将指定通知标记为已读
     *
     * @param userId         用户ID
     * @param notificationId 通知ID
     */
    void markAsRead(Long userId, Long notificationId);

    /**
     * 标记所有通知为已读
     * 将用户所有未读通知标记为已读
     *
     * @param userId 用户ID
     * @return 已标记数量
     */
    Integer markAllAsRead(Long userId);

    /**
     * 删除通知
     * 删除指定的通知
     *
     * @param userId         用户ID
     * @param notificationId 通知ID
     */
    void deleteNotification(Long userId, Long notificationId);

    /**
     * 删除所有已读通知
     * 删除用户所有已读通知
     *
     * @param userId 用户ID
     * @return 已删除数量
     */
    Integer deleteAllRead(Long userId);

    /**
     * 发送订阅通知
     * 发送订阅相关的通知（订阅成功、续费、到期等）
     *
     * @param userId   用户ID
     * @param subtype  通知子类型
     * @param params   通知参数
     */
    void sendSubscriptionNotification(Long userId, String subtype, java.util.Map<String, String> params);

    /**
     * 发送支付通知
     * 发送支付相关的通知（支付成功、退款等）
     *
     * @param userId  用户ID
     * @param subtype 通知子类型
     * @param params  通知参数
     */
    void sendPaymentNotification(Long userId, String subtype, java.util.Map<String, String> params);

    /**
     * 发送Quiz通知
     * 发送Quiz相关的通知（Quiz完成、结果生成等）
     *
     * @param userId  用户ID
     * @param subtype 通知子类型
     * @param params  通知参数
     */
    void sendQuizNotification(Long userId, String subtype, java.util.Map<String, String> params);
}