package com.fashion.order.service;

import com.fashion.order.dto.request.CancelSubscriptionRequest;
import com.fashion.order.dto.request.CreateSubscriptionRequest;
import com.fashion.order.dto.request.StripeWebhookRequest;
import com.fashion.order.dto.response.PaymentResponse;
import com.fashion.order.dto.response.SubscriptionPlanResponse;
import com.fashion.order.dto.response.SubscriptionResponse;

import java.util.List;

/**
 * 订单服务接口
 * 定义订阅管理、订单处理、支付的核心业务方法
 *
 * @author Fashion Team
 */
public interface OrderService {

    /**
     * 获取订阅方案列表
     * 返回所有可用的订阅方案
     *
     * @return 订阅方案列表
     */
    List<SubscriptionPlanResponse> getSubscriptionPlans();

    /**
     * 获取当前订阅
     * 获取用户当前的订阅信息
     *
     * @param userId 用户ID
     * @return 当前订阅信息
     */
    SubscriptionResponse getCurrentSubscription(Long userId);

    /**
     * 创建订阅
     * 创建新的Stripe订阅
     *
     * @param userId  用户ID
     * @param request 创建订阅请求
     * @return 支付响应
     */
    PaymentResponse createSubscription(Long userId, CreateSubscriptionRequest request);

    /**
     * 取消订阅
     * 取消用户的订阅
     *
     * @param userId  用户ID
     * @param request 取消订阅请求
     * @return 订阅响应
     */
    SubscriptionResponse cancelSubscription(Long userId, CancelSubscriptionRequest request);

    /**
     * 恢复订阅
     * 恢复已取消但未到期的订阅
     *
     * @param userId 用户ID
     * @return 订阅响应
     */
    SubscriptionResponse resumeSubscription(Long userId);

    /**
     * 更新订阅方案
     * 变更用户的订阅方案
     *
     * @param userId 用户ID
     * @param newPlan 新订阅方案
     * @return 订阅响应
     */
    SubscriptionResponse changePlan(Long userId, String newPlan);

    /**
     * 处理Stripe Webhook回调
     * 处理Stripe支付相关的回调事件
     *
     * @param request Stripe Webhook请求
     * @return 处理结果
     */
    String handleStripeWebhook(StripeWebhookRequest request);

    /**
     * 获取支付历史
     * 获取用户的支付历史记录
     *
     * @param userId 用户ID
     * @param page   页码
     * @param size   每页大小
     * @return 支付历史分页列表
     */
    Object getPaymentHistory(Long userId, int page, int size);

    /**
     * 获取订阅状态描述
     * 根据订阅状态返回可读的描述
     *
     * @param status 订阅状态
     * @return 状态描述
     */
    String getStatusDescription(String status);

    /**
     * 检查用户是否可以进行AI分析
     *
     * @param userId 用户ID
     * @return 是否可以进行分析
     */
    boolean canPerformAnalysis(Long userId);

    /**
     * 消耗一次分析次数
     *
     * @param userId 用户ID
     */
    void consumeAnalysisQuota(Long userId);
}