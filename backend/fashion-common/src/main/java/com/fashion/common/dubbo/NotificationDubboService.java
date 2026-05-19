package com.fashion.common.dubbo;

import com.fashion.common.R;

import java.util.Map;

/**
 * 通知服务 Dubbo 接口
 * 提供跨服务的通知发送能力
 */
public interface NotificationDubboService {

    /**
     * 发送订阅相关通知
     *
     * @param userId 用户ID
     * @param subtype 子类型
     * @param params 参数
     */
    void sendSubscriptionNotification(Long userId, String subtype, Map<String, String> params);

    /**
     * 发送支付相关通知
     *
     * @param userId 用户ID
     * @param subtype 子类型
     * @param params 参数
     */
    void sendPaymentNotification(Long userId, String subtype, Map<String, String> params);

    /**
     * 发送Quiz相关通知
     *
     * @param userId 用户ID
     * @param subtype 子类型
     * @param params 参数
     */
    void sendQuizNotification(Long userId, String subtype, Map<String, String> params);

    /**
     * 发送系统通知
     *
     * @param userId 用户ID
     * @param title 标题
     * @param content 内容
     */
    void sendSystemNotification(Long userId, String title, String content);

    /**
     * 获取用户未读通知数量
     *
     * @param userId 用户ID
     * @return 未读数量
     */
    R<Integer> getUnreadCount(Long userId);
}