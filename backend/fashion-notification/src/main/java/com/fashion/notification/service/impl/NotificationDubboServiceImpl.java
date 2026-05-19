package com.fashion.notification.service.impl;

import com.fashion.common.R;
import com.fashion.common.dubbo.NotificationDubboService;
import com.fashion.notification.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 通知服务 Dubbo 实现
 * 提供跨服务的通知发送能力
 */
@Slf4j
@DubboService
@RequiredArgsConstructor
public class NotificationDubboServiceImpl implements NotificationDubboService {

    private final NotificationServiceImpl notificationService;
    private final NotificationMapper notificationMapper;

    @Override
    public void sendSubscriptionNotification(Long userId, String subtype, Map<String, String> params) {
        log.info("Dubbo调用: 发送订阅通知, userId={}, subtype={}", userId, subtype);
        notificationService.sendSubscriptionNotification(userId, subtype, params);
    }

    @Override
    public void sendPaymentNotification(Long userId, String subtype, Map<String, String> params) {
        log.info("Dubbo调用: 发送支付通知, userId={}, subtype={}", userId, subtype);
        notificationService.sendPaymentNotification(userId, subtype, params);
    }

    @Override
    public void sendQuizNotification(Long userId, String subtype, Map<String, String> params) {
        log.info("Dubbo调用: 发送Quiz通知, userId={}, subtype={}", userId, subtype);
        notificationService.sendQuizNotification(userId, subtype, params);
    }

    @Override
    public void sendSystemNotification(Long userId, String title, String content) {
        log.info("Dubbo调用: 发送系统通知, userId={}, title={}", userId, title);
        notificationService.sendSystemNotification(userId, title, content);
    }

    @Override
    public R<Integer> getUnreadCount(Long userId) {
        log.info("Dubbo调用: 获取未读通知数量, userId={}", userId);
        return R.ok(notificationService.getUnreadCount(userId));
    }
}