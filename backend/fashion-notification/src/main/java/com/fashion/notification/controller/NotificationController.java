package com.fashion.notification.controller;

import com.fashion.common.result.R;
import com.fashion.notification.dto.request.BatchSendNotificationRequest;
import com.fashion.notification.dto.request.SendNotificationRequest;
import com.fashion.notification.dto.response.NotificationResponse;
import com.fashion.notification.dto.response.SendResultResponse;
import com.fashion.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知控制器
 * 提供通知发送、管理的RESTful API接口
 *
 * @author Fashion Team
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "通知接口", description = "通知发送、管理相关接口")
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 健康检查接口
     * 用于服务监控
     *
     * @return 健康状态
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查服务是否正常运行")
    public R<String> health() {
        return R.ok("Notification服务运行正常", "OK");
    }

    /**
     * 发送通知
     * 向指定用户发送通知消息
     *
     * @param request 发送通知请求
     * @return 发送结果
     */
    @PostMapping("/send")
    @Operation(summary = "发送通知", description = "向指定用户发送通知消息")
    @ResponseStatus(HttpStatus.CREATED)
    public R<SendResultResponse> sendNotification(@Valid @RequestBody SendNotificationRequest request) {
        log.info("发送通知: userId={}, type={}, title={}",
                request.getUserId(), request.getType(), request.getTitle());
        return R.ok("通知发送成功", notificationService.sendNotification(request));
    }

    /**
     * 批量发送通知
     * 向多个用户发送相同的通知
     *
     * @param request 批量发送请求
     * @return 发送结果
     */
    @PostMapping("/batch-send")
    @Operation(summary = "批量发送通知", description = "向多个用户发送相同的通知")
    public R<SendResultResponse> batchSendNotification(@Valid @RequestBody BatchSendNotificationRequest request) {
        log.info("批量发送通知: userCount={}, type={}, title={}",
                request.getUserIds().size(), request.getType(), request.getTitle());
        return R.ok("批量发送完成", notificationService.batchSendNotification(request));
    }

    /**
     * 获取通知列表
     * 获取当前用户的通知历史
     *
     * @param userId 用户ID
     * @param page   页码（默认1）
     * @param size   每页大小（默认10）
     * @param type   通知类型（可选）
     * @param isRead 是否已读（可选）
     * @return 通知分页列表
     */
    @GetMapping
    @Operation(summary = "获取通知列表", description = "获取当前用户的通知历史")
    public R<Object> getNotifications(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Parameter(description = "页码", example = "1")
            @RequestParam(value = "page", defaultValue = "1") int page,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(value = "size", defaultValue = "10") int size,
            @Parameter(description = "通知类型")
            @RequestParam(value = "type", required = false) String type,
            @Parameter(description = "是否已读")
            @RequestParam(value = "isRead", required = false) Boolean isRead) {
        log.info("获取通知列表: userId={}, page={}, size={}, type={}, isRead={}",
                userId, page, size, type, isRead);
        return R.ok(notificationService.getNotifications(userId, page, size, type, isRead));
    }

    /**
     * 获取未读通知数量
     * 获取用户未读通知的数量
     *
     * @param userId 用户ID
     * @return 未读通知数量
     */
    @GetMapping("/unread-count")
    @Operation(summary = "获取未读通知数量", description = "获取用户未读通知的数量")
    public R<Integer> getUnreadCount(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId) {
        log.info("获取未读通知数量: userId={}", userId);
        return R.ok(notificationService.getUnreadCount(userId));
    }

    /**
     * 标记通知为已读
     * 将指定通知标记为已读
     *
     * @param userId         用户ID
     * @param notificationId 通知ID
     * @return 操作结果
     */
    @PutMapping("/{notificationId}/read")
    @Operation(summary = "标记通知为已读", description = "将指定通知标记为已读")
    public R<Void> markAsRead(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Parameter(description = "通知ID", required = true)
            @PathVariable("notificationId") Long notificationId) {
        log.info("标记通知为已读: userId={}, notificationId={}", userId, notificationId);
        notificationService.markAsRead(userId, notificationId);
        return R.ok("标记成功", null);
    }

    /**
     * 标记所有通知为已读
     * 将用户所有未读通知标记为已读
     *
     * @param userId 用户ID
     * @return 已标记数量
     */
    @PutMapping("/read-all")
    @Operation(summary = "标记所有通知为已读", description = "将用户所有未读通知标记为已读")
    public R<Integer> markAllAsRead(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId) {
        log.info("标记所有通知为已读: userId={}", userId);
        return R.ok("已标记" + notificationService.markAllAsRead(userId) + "条通知为已读",
                notificationService.markAllAsRead(userId));
    }

    /**
     * 删除通知
     * 删除指定的通知
     *
     * @param userId         用户ID
     * @param notificationId 通知ID
     * @return 操作结果
     */
    @DeleteMapping("/{notificationId}")
    @Operation(summary = "删除通知", description = "删除指定的通知")
    public R<Void> deleteNotification(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Parameter(description = "通知ID", required = true)
            @PathVariable("notificationId") Long notificationId) {
        log.info("删除通知: userId={}, notificationId={}", userId, notificationId);
        notificationService.deleteNotification(userId, notificationId);
        return R.ok("删除成功", null);
    }

    /**
     * 删除所有已读通知
     * 删除用户所有已读通知
     *
     * @param userId 用户ID
     * @return 已删除数量
     */
    @DeleteMapping("/read")
    @Operation(summary = "删除所有已读通知", description = "删除用户所有已读通知")
    public R<Integer> deleteAllRead(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId) {
        log.info("删除所有已读通知: userId={}", userId);
        return R.ok("已删除" + notificationService.deleteAllRead(userId) + "条已读通知",
                notificationService.deleteAllRead(userId));
    }
}