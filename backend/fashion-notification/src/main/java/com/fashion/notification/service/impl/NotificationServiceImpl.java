package com.fashion.notification.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fashion.notification.dto.request.BatchSendNotificationRequest;
import com.fashion.notification.dto.request.SendNotificationRequest;
import com.fashion.notification.dto.response.NotificationResponse;
import com.fashion.notification.dto.response.SendResultResponse;
import com.fashion.notification.entity.Notification;
import com.fashion.notification.entity.NotificationTemplate;
import com.fashion.notification.mapper.NotificationMapper;
import com.fashion.notification.mapper.NotificationTemplateMapper;
import com.fashion.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 通知服务实现类
 * 实现通知发送、管理的核心业务逻辑
 *
 * @author Fashion Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;
    private final NotificationTemplateMapper templateMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final JavaMailSender mailSender;
    private final ObjectMapper objectMapper;

    private static final String UNREAD_COUNT_KEY = "notification:unread:";

    /**
     * 预定义通知模板
     */
    private static final Map<String, Map<String, String>> TEMPLATES = new HashMap<>();

    static {
        // 订阅相关模板
        Map<String, String> subscriptionTemplates = new HashMap<>();
        subscriptionTemplates.put("subscription_created", "恭喜！您的订阅已成功激活");
        subscriptionTemplates.put("subscription_renewed", "您的订阅已成功续费");
        subscriptionTemplates.put("subscription_expiring", "您的订阅即将到期");
        subscriptionTemplates.put("subscription_expired", "您的订阅已到期");
        subscriptionTemplates.put("subscription_canceled", "您的订阅已取消");
        TEMPLATES.put("subscription", subscriptionTemplates);

        // 支付相关模板
        Map<String, String> paymentTemplates = new HashMap<>();
        paymentTemplates.put("payment_success", "支付成功");
        paymentTemplates.put("payment_failed", "支付失败");
        paymentTemplates.put("refund_success", "退款成功");
        TEMPLATES.put("payment", paymentTemplates);

        // Quiz相关模板
        Map<String, String> quizTemplates = new HashMap<>();
        quizTemplates.put("quiz_completed", "Quiz已完成");
        quizTemplates.put("analysis_ready", "分析结果已生成");
        quizTemplates.put("recommendation_ready", "穿搭推荐已更新");
        TEMPLATES.put("quiz", quizTemplates);

        // 系统相关模板
        Map<String, String> systemTemplates = new HashMap<>();
        systemTemplates.put("welcome", "欢迎使用AI Fashion Analyzer");
        systemTemplates.put("points_earned", "您获得了新积分");
        systemTemplates.put("vip_upgraded", "恭喜升级为VIP会员");
        TEMPLATES.put("system", systemTemplates);
    }

    @Override
    @Transactional
    public SendResultResponse sendNotification(SendNotificationRequest request) {
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;

        // 解析通知渠道
        List<String> channels = parseChannels(request.getChannels());

        for (String channel : channels) {
            try {
                switch (channel) {
                    case "in_app":
                        sendInAppNotification(request);
                        successCount++;
                        break;
                    case "email":
                        sendEmailNotification(request);
                        successCount++;
                        break;
                    case "push":
                        sendPushNotification(request);
                        successCount++;
                        break;
                    default:
                        log.warn("不支持的通知渠道: {}", channel);
                        failureCount++;
                        errors.add("不支持的渠道: " + channel);
                }
            } catch (Exception e) {
                log.error("发送通知失败: channel={}, error={}", channel, e.getMessage(), e);
                failureCount++;
                errors.add(channel + "发送失败: " + e.getMessage());
            }
        }

        return SendResultResponse.builder()
                .successCount(successCount)
                .failureCount(failureCount)
                .totalCount(successCount + failureCount)
                .errors(errors.isEmpty() ? null : errors)
                .build();
    }

    @Override
    @Transactional
    public SendResultResponse batchSendNotification(BatchSendNotificationRequest request) {
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;

        for (Long userId : request.getUserIds()) {
            try {
                SendNotificationRequest singleRequest = new SendNotificationRequest();
                singleRequest.setUserId(userId);
                singleRequest.setType(request.getType());
                singleRequest.setTitle(request.getTitle());
                singleRequest.setContent(request.getContent());
                singleRequest.setChannels(request.getChannels());
                singleRequest.setLinkUrl(request.getLinkUrl());

                SendResultResponse result = sendNotification(singleRequest);
                successCount += result.getSuccessCount();
                failureCount += result.getFailureCount();

                if (result.getErrors() != null) {
                    errors.addAll(result.getErrors());
                }
            } catch (Exception e) {
                log.error("批量发送通知失败: userId={}, error={}", userId, e.getMessage(), e);
                failureCount++;
                errors.add("用户" + userId + "发送失败: " + e.getMessage());
            }
        }

        return SendResultResponse.builder()
                .successCount(successCount)
                .failureCount(failureCount)
                .totalCount(successCount + failureCount)
                .errors(errors.isEmpty() ? null : errors)
                .build();
    }

    @Override
    public Object getNotifications(Long userId, int page, int size, String type, Boolean isRead) {
        Page<Notification> pageResult = new Page<>(page, size);
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .eq(Notification::getIsDelete, 0);

        if (type != null && !type.isEmpty()) {
            wrapper.eq(Notification::getType, type);
        }

        if (isRead != null) {
            wrapper.eq(Notification::getIsRead, isRead ? 1 : 0);
        }

        wrapper.orderByDesc(Notification::getCreateTime);

        Page<Notification> resultPage = notificationMapper.selectPage(pageResult, wrapper);

        List<NotificationResponse> responses = resultPage.getRecords().stream()
                .map(this::buildNotificationResponse)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("records", responses);
        response.put("total", resultPage.getTotal());
        response.put("pages", resultPage.getPages());
        response.put("current", resultPage.getCurrent());
        response.put("size", resultPage.getSize());

        return response;
    }

    @Override
    public Integer getUnreadCount(Long userId) {
        String key = UNREAD_COUNT_KEY + userId;
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            return Integer.parseInt(cached.toString());
        }

        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0)
                .eq(Notification::getIsDelete, 0);

        long count = notificationMapper.selectCount(wrapper);
        redisTemplate.opsForValue().set(key, (int) count);

        return (int) count;
    }

    @Override
    @Transactional
    public void markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null) {
            throw new RuntimeException("通知不存在");
        }

        if (!notification.getUserId().equals(userId)) {
            throw new RuntimeException("无权访问此通知");
        }

        notification.setIsRead(1);
        notification.setReadTime(LocalDateTime.now());
        notificationMapper.updateById(notification);

        // 更新未读计数
        decrementUnreadCount(userId);

        log.info("标记通知为已读: userId={}, notificationId={}", userId, notificationId);
    }

    @Override
    @Transactional
    public Integer markAllAsRead(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0)
                .eq(Notification::getIsDelete, 0);

        Notification notification = new Notification();
        notification.setIsRead(1);
        notification.setReadTime(LocalDateTime.now());

        int count = notificationMapper.update(notification, wrapper);

        // 清零未读计数
        String key = UNREAD_COUNT_KEY + userId;
        redisTemplate.opsForValue().set(key, 0);

        log.info("标记所有通知为已读: userId={}, count={}", userId, count);

        return count;
    }

    @Override
    @Transactional
    public void deleteNotification(Long userId, Long notificationId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null) {
            throw new RuntimeException("通知不存在");
        }

        if (!notification.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此通知");
        }

        notification.setIsDelete(1);
        notificationMapper.updateById(notification);

        // 如果是未读通知，减少计数
        if (notification.getIsRead() == 0) {
            decrementUnreadCount(userId);
        }

        log.info("删除通知: userId={}, notificationId={}", userId, notificationId);
    }

    @Override
    @Transactional
    public Integer deleteAllRead(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 1)
                .eq(Notification::getIsDelete, 0);

        Notification notification = new Notification();
        notification.setIsDelete(1);

        int count = notificationMapper.update(notification, wrapper);

        log.info("删除所有已读通知: userId={}, count={}", userId, count);

        return count;
    }

    @Override
    public void sendSubscriptionNotification(Long userId, String subtype, Map<String, String> params) {
        String title = getTemplateTitle("subscription", subtype);
        String content = getTemplateContent("subscription", subtype);

        // 替换模板变量
        content = replaceVariables(content, params);

        SendNotificationRequest request = new SendNotificationRequest();
        request.setUserId(userId);
        request.setType("subscription");
        request.setTitle(title);
        request.setContent(content);
        request.setChannels("in_app,email");
        request.setResourceType("subscription");

        sendNotification(request);
    }

    @Override
    public void sendPaymentNotification(Long userId, String subtype, Map<String, String> params) {
        String title = getTemplateTitle("payment", subtype);
        String content = getTemplateContent("payment", subtype);

        content = replaceVariables(content, params);

        SendNotificationRequest request = new SendNotificationRequest();
        request.setUserId(userId);
        request.setType("payment");
        request.setTitle(title);
        request.setContent(content);
        request.setChannels("in_app,email");
        request.setResourceType("payment");

        sendNotification(request);
    }

    @Override
    public void sendQuizNotification(Long userId, String subtype, Map<String, String> params) {
        String title = getTemplateTitle("quiz", subtype);
        String content = getTemplateContent("quiz", subtype);

        content = replaceVariables(content, params);

        SendNotificationRequest request = new SendNotificationRequest();
        request.setUserId(userId);
        request.setType("quiz");
        request.setTitle(title);
        request.setContent(content);
        request.setChannels("in_app");
        request.setResourceType("quiz");

        sendNotification(request);
    }

    /**
     * 发送站内通知
     */
    private void sendInAppNotification(SendNotificationRequest request) {
        Notification notification = new Notification();
        notification.setUserId(request.getUserId());
        notification.setType(request.getType());
        notification.setTitle(request.getTitle());
        notification.setContent(request.getContent());
        notification.setResourceType(request.getResourceType());
        notification.setResourceId(request.getResourceId());
        notification.setLinkUrl(request.getLinkUrl());
        notification.setIsRead(0);
        notification.setChannel("in_app");
        notification.setStatus("sent");
        notification.setSentTime(LocalDateTime.now());
        notification.setCreateTime(LocalDateTime.now());
        notification.setIsDelete(0);

        notificationMapper.insert(notification);

        // 增加未读计数
        incrementUnreadCount(request.getUserId());

        log.info("发送站内通知: userId={}, title={}", request.getUserId(), request.getTitle());
    }

    /**
     * 发送邮件通知
     */
    private void sendEmailNotification(SendNotificationRequest request) {
        // 实际项目中应获取用户的邮箱地址
        String userEmail = getUserEmail(request.getUserId());

        if (userEmail == null || userEmail.isEmpty()) {
            log.warn("用户邮箱不存在: userId={}", request.getUserId());
            return;
        }

        // 异步发送邮件
        CompletableFuture.runAsync(() -> {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom("noreply@fashion-app.com");
                message.setTo(userEmail);
                message.setSubject(request.getTitle());
                message.setText(request.getContent());

                mailSender.send(message);

                log.info("发送邮件通知成功: userId={}, email={}", request.getUserId(), userEmail);
            } catch (Exception e) {
                log.error("发送邮件通知失败: userId={}, error={}", request.getUserId(), e.getMessage(), e);
            }
        });
    }

    /**
     * 发送推送通知
     */
    private void sendPushNotification(SendNotificationRequest request) {
        // 实际项目中应集成推送服务（如Firebase Cloud Messaging）
        log.info("发送推送通知: userId={}, title={}", request.getUserId(), request.getTitle());

        // TODO: 集成FCM/APNs推送服务
    }

    /**
     * 解析通知渠道
     */
    private List<String> parseChannels(String channels) {
        if (channels == null || channels.isEmpty()) {
            return Collections.singletonList("in_app"); // 默认站内通知
        }
        return Arrays.asList(channels.split(","));
    }

    /**
     * 获取模板标题
     */
    private String getTemplateTitle(String type, String subtype) {
        Map<String, String> templates = TEMPLATES.get(type);
        if (templates == null) {
            return type + "_" + subtype;
        }
        return templates.getOrDefault(subtype, type + "_" + subtype);
    }

    /**
     * 获取模板内容
     */
    private String getTemplateContent(String type, String subtype) {
        // 实际项目中应从数据库获取模板
        Map<String, String> templates = TEMPLATES.get(type);
        if (templates == null) {
            return subtype;
        }
        return templates.getOrDefault(subtype, subtype);
    }

    /**
     * 替换模板变量
     */
    private String replaceVariables(String template, Map<String, String> variables) {
        if (variables == null || variables.isEmpty()) {
            return template;
        }

        String result = template;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return result;
    }

    /**
     * 获取用户邮箱
     */
    private String getUserEmail(Long userId) {
        // 实际项目中应调用用户服务获取邮箱
        return "user" + userId + "@example.com";
    }

    /**
     * 增加未读计数
     */
    private void incrementUnreadCount(Long userId) {
        String key = UNREAD_COUNT_KEY + userId;
        redisTemplate.opsForValue().increment(key);
    }

    /**
     * 减少未读计数
     */
    private void decrementUnreadCount(Long userId) {
        String key = UNREAD_COUNT_KEY + userId;
        Long count = redisTemplate.opsForValue().decrement(key);
        if (count != null && count < 0) {
            redisTemplate.opsForValue().set(key, 0);
        }
    }

    /**
     * 构建通知响应
     */
    private NotificationResponse buildNotificationResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .userId(notification.getUserId())
                .type(notification.getType())
                .title(notification.getTitle())
                .content(notification.getContent())
                .resourceType(notification.getResourceType())
                .resourceId(notification.getResourceId())
                .linkUrl(notification.getLinkUrl())
                .isRead(notification.getIsRead() == 1)
                .readTime(notification.getReadTime())
                .channel(notification.getChannel())
                .createTime(notification.getCreateTime())
                .build();
    }
}