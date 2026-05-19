package com.fashion.order.controller;

import com.fashion.common.result.R;
import com.fashion.order.dto.request.CancelSubscriptionRequest;
import com.fashion.order.dto.request.CreateSubscriptionRequest;
import com.fashion.order.dto.request.StripeWebhookRequest;
import com.fashion.order.dto.response.PaymentResponse;
import com.fashion.order.dto.response.SubscriptionPlanResponse;
import com.fashion.order.dto.response.SubscriptionResponse;
import com.fashion.order.service.OrderService;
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
 * 订单控制器
 * 提供订阅管理、订单处理、支付相关的RESTful API接口
 *
 * @author Fashion Team
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/subscription")
@RequiredArgsConstructor
@Tag(name = "订阅接口", description = "订阅管理、订单处理、支付相关接口")
public class OrderController {

    private final OrderService orderService;

    /**
     * 健康检查接口
     * 用于服务监控
     *
     * @return 健康状态
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查服务是否正常运行")
    public R<String> health() {
        return R.ok("Order服务运行正常", "OK");
    }

    /**
     * 获取订阅方案列表
     * 返回所有可用的订阅方案及其价格
     *
     * @return 订阅方案列表
     */
    @GetMapping("/plans")
    @Operation(summary = "获取订阅方案", description = "返回所有可用的订阅方案及其详细信息")
    public R<List<SubscriptionPlanResponse>> getPlans() {
        log.info("获取订阅方案列表");
        return R.ok(orderService.getSubscriptionPlans());
    }

    /**
     * 获取当前订阅
     * 获取当前登录用户的订阅信息
     *
     * @param userId 用户ID（从请求头X-User-Id获取）
     * @return 当前订阅信息
     */
    @GetMapping("/current")
    @Operation(summary = "获取当前订阅", description = "获取当前登录用户的订阅信息")
    public R<SubscriptionResponse> getCurrentSubscription(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId) {
        log.info("获取当前订阅: userId={}", userId);
        return R.ok(orderService.getCurrentSubscription(userId));
    }

    /**
     * 创建订阅
     * 创建新的Stripe订阅，跳转到Stripe Checkout
     *
     * @param userId  用户ID
     * @param request 创建订阅请求
     * @return 支付响应，包含Stripe Checkout URL
     */
    @PostMapping("/create")
    @Operation(summary = "创建订阅", description = "创建新的Stripe订阅，返回支付页面URL")
    @ResponseStatus(HttpStatus.CREATED)
    public R<PaymentResponse> createSubscription(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreateSubscriptionRequest request) {
        log.info("创建订阅: userId={}, plan={}", userId, request.getPlan());
        return R.ok("订阅创建成功，请完成支付", orderService.createSubscription(userId, request));
    }

    /**
     * 取消订阅
     * 取消用户的订阅，可以选择立即取消或到期取消
     *
     * @param userId  用户ID
     * @param request 取消订阅请求
     * @return 取消后的订阅信息
     */
    @PutMapping("/cancel")
    @Operation(summary = "取消订阅", description = "取消用户的订阅，可以选择立即取消或到期取消")
    public R<SubscriptionResponse> cancelSubscription(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CancelSubscriptionRequest request) {
        log.info("取消订阅: userId={}, cancelImmediately={}", userId, request.getCancelImmediately());
        return R.ok("订阅已取消", orderService.cancelSubscription(userId, request));
    }

    /**
     * 恢复订阅
     * 恢复已取消但未到期的订阅
     *
     * @param userId 用户ID
     * @return 恢复后的订阅信息
     */
    @PutMapping("/resume")
    @Operation(summary = "恢复订阅", description = "恢复已取消但未到期的订阅")
    public R<SubscriptionResponse> resumeSubscription(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId) {
        log.info("恢复订阅: userId={}", userId);
        return R.ok("订阅已恢复", orderService.resumeSubscription(userId));
    }

    /**
     * 变更订阅方案
     * 变更用户的订阅方案（如从月度升级到年度）
     *
     * @param userId  用户ID
     * @param newPlan 新订阅方案
     * @return 变更后的订阅信息
     */
    @PutMapping("/change-plan")
    @Operation(summary = "变更订阅方案", description = "变更用户的订阅方案")
    public R<SubscriptionResponse> changePlan(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Parameter(description = "新订阅方案", example = "premium_yearly")
            @RequestParam("newPlan") String newPlan) {
        log.info("变更订阅方案: userId={}, newPlan={}", userId, newPlan);
        return R.ok("订阅方案已变更", orderService.changePlan(userId, newPlan));
    }

    /**
     * 获取支付历史
     * 获取用户的支付历史记录
     *
     * @param userId 用户ID
     * @param page   页码（默认1）
     * @param size   每页大小（默认10）
     * @return 支付历史分页列表
     */
    @GetMapping("/payment-history")
    @Operation(summary = "获取支付历史", description = "获取用户的支付历史记录")
    public R<Object> getPaymentHistory(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Parameter(description = "页码", example = "1")
            @RequestParam(value = "page", defaultValue = "1") int page,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(value = "size", defaultValue = "10") int size) {
        log.info("获取支付历史: userId={}, page={}, size={}", userId, page, size);
        return R.ok(orderService.getPaymentHistory(userId, page, size));
    }

    /**
     * 处理Stripe Webhook回调
     * 处理Stripe支付相关的回调事件
     *
     * @param request Stripe Webhook请求
     * @return 处理结果
     */
    @PostMapping("/stripe-webhook")
    @Operation(summary = "Stripe Webhook回调", description = "处理Stripe支付相关的回调事件")
    public R<String> handleStripeWebhook(@RequestBody StripeWebhookRequest request) {
        log.info("收到Stripe Webhook: type={}", request.getType());
        String result = orderService.handleStripeWebhook(request);
        return R.ok("Webhook处理完成", result);
    }
}