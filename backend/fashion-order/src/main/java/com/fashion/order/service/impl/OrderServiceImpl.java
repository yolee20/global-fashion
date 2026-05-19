package com.fashion.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fashion.common.exception.BusinessException;
import com.fashion.order.dto.request.CancelSubscriptionRequest;
import com.fashion.order.dto.request.CreateSubscriptionRequest;
import com.fashion.order.dto.request.StripeWebhookRequest;
import com.fashion.order.dto.response.PaymentResponse;
import com.fashion.order.dto.response.SubscriptionPlanResponse;
import com.fashion.order.dto.response.SubscriptionResponse;
import com.fashion.order.entity.Order;
import com.fashion.order.entity.PaymentHistory;
import com.fashion.order.entity.Subscription;
import com.fashion.order.mapper.OrderMapper;
import com.fashion.order.mapper.PaymentHistoryMapper;
import com.fashion.order.mapper.SubscriptionMapper;
import com.fashion.order.service.OrderService;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.*;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.param.subscriptions.SubscriptionCreateParams;
import com.stripe.param.subscriptions.SubscriptionUpdateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

/**
 * 订单服务实现类
 * 实现订阅管理、订单处理、Stripe支付的核心业务逻辑
 *
 * @author Fashion Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final SubscriptionMapper subscriptionMapper;
    private final PaymentHistoryMapper paymentHistoryMapper;
    private final OrderMapper orderMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${stripe.api-key}")
    private String stripeApiKey;

    @Value("${stripe.publishable-key}")
    private String stripePublishableKey;

    private static final String FREE_ANALYSIS_QUOTA_KEY = "user:free_analysis:";

    /**
     * 订阅方案定义
     */
    private static final Map<String, SubscriptionPlanResponse> PLANS = new LinkedHashMap<>();

    static {
        PLANS.put("free", SubscriptionPlanResponse.builder()
                .planId("free")
                .name("Free")
                .price(0)
                .priceDisplay("$0")
                .currency("USD")
                .interval("forever")
                .features(Arrays.asList(
                        "基础Quiz",
                        "3次AI分析",
                        "基础穿搭推荐"
                ))
                .recommended(false)
                .trialDays(0)
                .build());

        PLANS.put("premium_monthly", SubscriptionPlanResponse.builder()
                .planId("premium_monthly")
                .name("Premium Monthly")
                .price(999)
                .priceDisplay("$9.99/mo")
                .currency("USD")
                .interval("month")
                .features(Arrays.asList(
                        "无限AI分析",
                        "每日穿搭推荐",
                        "优先客服支持",
                        "无广告体验",
                        "会员专属内容"
                ))
                .recommended(true)
                .trialDays(7)
                .build());

        PLANS.put("premium_yearly", SubscriptionPlanResponse.builder()
                .planId("premium_yearly")
                .name("Premium Yearly")
                .price(7999)
                .priceDisplay("$79.99/yr")
                .currency("USD")
                .interval("year")
                .features(Arrays.asList(
                        "全部Monthly功能",
                        "年费专属优惠",
                        "优先客服响应",
                        "提前体验新功能"
                ))
                .recommended(false)
                .trialDays(14)
                .build());
    }

    @Override
    public List<SubscriptionPlanResponse> getSubscriptionPlans() {
        return new ArrayList<>(PLANS.values());
    }

    @Override
    public SubscriptionResponse getCurrentSubscription(Long userId) {
        Subscription subscription = getActiveSubscription(userId);

        if (subscription == null) {
            // 返回Free用户信息
            return SubscriptionResponse.builder()
                    .userId(userId)
                    .plan("free")
                    .planName("Free")
                    .status("active")
                    .statusDescription("免费用户")
                    .isTrial(false)
                    .remainingAnalyses(getRemainingFreeAnalyses(userId))
                    .build();
        }

        return buildSubscriptionResponse(subscription);
    }

    @Override
    @Transactional
    public PaymentResponse createSubscription(Long userId, CreateSubscriptionRequest request) {
        // 初始化Stripe
        Stripe.apiKey = stripeApiKey;

        // 如果是Free方案，直接创建本地订阅记录
        if ("free".equals(request.getPlan())) {
            return createFreeSubscription(userId);
        }

        try {
            // 创建Stripe Checkout Session
            SessionCreateParams.Builder paramsBuilder = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                    .setSuccessUrl("https://fashion-app.com/subscription/success?session_id={CHECKOUT_SESSION_ID}")
                    .setCancelUrl("https://fashion-app.com/subscription/cancel");

            // 添加订阅方案
            SubscriptionPlanResponse plan = PLANS.get(request.getPlan());
            if (plan == null) {
                throw new BusinessException(400, "无效的订阅方案");
            }

            // 构建价格参数
            String priceId = plan.getStripePriceId();
            if (priceId != null && !priceId.isEmpty()) {
                paramsBuilder.addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setPrice(priceId)
                                .setQuantity(1L)
                                .build()
                );
            }

            // 如果有试用天数
            if (plan.getTrialDays() != null && plan.getTrialDays() > 0) {
                // 注意：Stripe的试用需要在价格中配置，这里简化处理
            }

            SessionCreateParams params = paramsBuilder.build();
            Session session = Session.create(params);

            // 创建本地订单记录
            Order order = new Order();
            order.setOrderNo(generateOrderNo());
            order.setUserId(userId);
            order.setOrderType("subscription");
            order.setAmount(plan.getPrice());
            order.setPaidAmount(0);
            order.setCurrency(plan.getCurrency());
            order.setStatus("pending");
            order.setPaymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "stripe");
            order.setStripeSessionId(session.getId());
            order.setExpireTime(LocalDateTime.now().plusMinutes(30));
            order.setCreateTime(LocalDateTime.now());
            order.setUpdateTime(LocalDateTime.now());
            order.setIsDelete(0);
            orderMapper.insert(order);

            // 创建支付响应
            return PaymentResponse.builder()
                    .id(order.getId())
                    .userId(userId)
                    .paymentType("subscription")
                    .plan(request.getPlan())
                    .amount(plan.getPrice())
                    .amountDisplay(plan.getPriceDisplay())
                    .currency(plan.getCurrency())
                    .status("pending")
                    .stripePaymentUrl(session.getUrl())
                    .stripeSessionId(session.getId())
                    .build();

        } catch (StripeException e) {
            log.error("创建Stripe订阅失败: userId={}, error={}", userId, e.getMessage(), e);
            throw new BusinessException(500, "创建订阅失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public SubscriptionResponse cancelSubscription(Long userId, CancelSubscriptionRequest request) {
        Subscription subscription = getActiveSubscription(userId);
        if (subscription == null) {
            throw new BusinessException(404, "没有找到有效的订阅");
        }

        Stripe.apiKey = stripeApiKey;

        try {
            // 如果有Stripe订阅ID，则在Stripe侧取消
            if (subscription.getStripeSubscriptionId() != null) {
                com.stripe.model.Subscription stripeSubscription =
                        com.stripe.model.Subscription.retrieve(subscription.getStripeSubscriptionId());

                if (Boolean.TRUE.equals(request.getCancelImmediately())) {
                    // 立即取消
                    stripeSubscription.cancel();
                    subscription.setCanceledTime(LocalDateTime.now());
                } else {
                    // 设置到期取消
                    Map<String, Object> params = new HashMap<>();
                    params.put("cancel_at_period_end", true);
                    stripeSubscription.update(params);
                    subscription.setCancelAtPeriodEnd(1);
                }
            }

            // 更新本地订阅状态
            if (Boolean.TRUE.equals(request.getCancelImmediately())) {
                subscription.setStatus("canceled");
                subscription.setCanceledTime(LocalDateTime.now());
            }
            subscription.setUpdateTime(LocalDateTime.now());
            subscriptionMapper.updateById(subscription);

            log.info("订阅取消: userId={}, plan={}, cancelImmediately={}",
                    userId, subscription.getPlan(), request.getCancelImmediately());

            return buildSubscriptionResponse(subscription);

        } catch (StripeException e) {
            log.error("取消订阅失败: userId={}, error={}", userId, e.getMessage(), e);
            throw new BusinessException(500, "取消订阅失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public SubscriptionResponse resumeSubscription(Long userId) {
        Subscription subscription = getSubscriptionByUserId(userId);
        if (subscription == null || !"canceled".equals(subscription.getStatus())) {
            throw new BusinessException(400, "没有已取消的订阅可以恢复");
        }

        Stripe.apiKey = stripeApiKey;

        try {
            if (subscription.getStripeSubscriptionId() != null) {
                com.stripe.model.Subscription stripeSubscription =
                        com.stripe.model.Subscription.retrieve(subscription.getStripeSubscriptionId());

                Map<String, Object> params = new HashMap<>();
                params.put("cancel_at_period_end", false);
                stripeSubscription.update(params);
            }

            subscription.setStatus("active");
            subscription.setCancelAtPeriodEnd(0);
            subscription.setCanceledTime(null);
            subscription.setUpdateTime(LocalDateTime.now());
            subscriptionMapper.updateById(subscription);

            log.info("订阅恢复: userId={}", userId);

            return buildSubscriptionResponse(subscription);

        } catch (StripeException e) {
            log.error("恢复订阅失败: userId={}, error={}", userId, e.getMessage(), e);
            throw new BusinessException(500, "恢复订阅失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public SubscriptionResponse changePlan(Long userId, String newPlan) {
        Subscription subscription = getActiveSubscription(userId);
        if (subscription == null) {
            throw new BusinessException(404, "没有找到有效的订阅");
        }

        SubscriptionPlanResponse planInfo = PLANS.get(newPlan);
        if (planInfo == null) {
            throw new BusinessException(400, "无效的订阅方案");
        }

        Stripe.apiKey = stripeApiKey;

        try {
            if (subscription.getStripeSubscriptionId() != null) {
                com.stripe.model.Subscription stripeSubscription =
                        com.stripe.model.Subscription.retrieve(subscription.getStripeSubscriptionId());

                // 更新订阅方案
                Map<String, Object> params = new HashMap<>();
                params.put("items", Collections.singletonList(
                        Collections.singletonMap("id", stripeSubscription.getItems().getData().get(0).getId())
                ));
                params.put("proration_behavior", "create_prorations");

                stripeSubscription.update(params);
            }

            // 更新本地订阅记录
            subscription.setPlan(newPlan);
            subscription.setUpdateTime(LocalDateTime.now());
            subscriptionMapper.updateById(subscription);

            log.info("订阅方案变更: userId={}, oldPlan={}, newPlan={}",
                    userId, subscription.getPlan(), newPlan);

            return buildSubscriptionResponse(subscription);

        } catch (StripeException e) {
            log.error("变更订阅方案失败: userId={}, error={}", userId, e.getMessage(), e);
            throw new BusinessException(500, "变更订阅方案失败: " + e.getMessage());
        }
    }

    @Override
    public String handleStripeWebhook(StripeWebhookRequest request) {
        try {
            Event event = objectMapper.readValue(request.getRawData(), Event.class);

            switch (event.getType()) {
                case "checkout.session.completed":
                    handleCheckoutSessionCompleted(event);
                    break;
                case "invoice.paid":
                    handleInvoicePaid(event);
                    break;
                case "invoice.payment_failed":
                    handleInvoicePaymentFailed(event);
                    break;
                case "customer.subscription.deleted":
                    handleSubscriptionDeleted(event);
                    break;
                default:
                    log.info("未处理的Stripe事件: type={}", event.getType());
            }

            return "OK";

        } catch (Exception e) {
            log.error("处理Stripe Webhook失败: error={}", e.getMessage(), e);
            throw new BusinessException(500, "处理Webhook失败: " + e.getMessage());
        }
    }

    @Override
    public Object getPaymentHistory(Long userId, int page, int size) {
        Page<PaymentHistory> pageResult = new Page<>(page, size);
        LambdaQueryWrapper<PaymentHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaymentHistory::getUserId, userId)
                .eq(PaymentHistory::getIsDelete, 0)
                .orderByDesc(PaymentHistory::getCreateTime);

        Page<PaymentHistory> resultPage = paymentHistoryMapper.selectPage(pageResult, wrapper);

        List<PaymentResponse> responses = new ArrayList<>();
        for (PaymentHistory ph : resultPage.getRecords()) {
            responses.add(buildPaymentResponse(ph));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("records", responses);
        response.put("total", resultPage.getTotal());
        response.put("pages", resultPage.getPages());
        response.put("current", resultPage.getCurrent());
        response.put("size", resultPage.getSize());

        return response;
    }

    @Override
    public String getStatusDescription(String status) {
        switch (status) {
            case "trialing":
                return "试用中";
            case "active":
                return "已激活";
            case "past_due":
                return "逾期未付";
            case "canceled":
                return "已取消";
            case "unpaid":
                return "未支付";
            default:
                return "未知状态";
        }
    }

    @Override
    public boolean canPerformAnalysis(Long userId) {
        Subscription subscription = getActiveSubscription(userId);

        // 如果有付费订阅，可以进行分析
        if (subscription != null && "active".equals(subscription.getStatus())) {
            return true;
        }

        // Free用户检查剩余次数
        return getRemainingFreeAnalyses(userId) > 0;
    }

    @Override
    @Transactional
    public void consumeAnalysisQuota(Long userId) {
        Subscription subscription = getActiveSubscription(userId);

        if (subscription != null && "active".equals(subscription.getStatus())) {
            // 付费用户不消耗次数
            return;
        }

        // Free用户消耗次数
        String key = FREE_ANALYSIS_QUOTA_KEY + userId;
        Long remaining = redisTemplate.opsForValue().decrement(key);

        if (remaining != null && remaining < 0) {
            // 恢复到0，因为不能为负数
            redisTemplate.opsForValue().set(key, 0);
            throw new BusinessException(403, "免费分析次数已用完，请升级到Premium");
        }

        log.info("消耗免费分析次数: userId={}, remaining={}", userId, remaining);
    }

    /**
     * 创建Free订阅
     */
    private PaymentResponse createFreeSubscription(Long userId) {
        Subscription subscription = new Subscription();
        subscription.setUserId(userId);
        subscription.setPlan("free");
        subscription.setStatus("active");
        subscription.setCreateTime(LocalDateTime.now());
        subscription.setUpdateTime(LocalDateTime.now());
        subscription.setIsDelete(0);

        // 设置Free用户每日3次分析
        String key = FREE_ANALYSIS_QUOTA_KEY + userId;
        redisTemplate.opsForValue().set(key, 3);

        subscriptionMapper.insert(subscription);

        log.info("创建Free订阅: userId={}", userId);

        return PaymentResponse.builder()
                .userId(userId)
                .subscriptionId(subscription.getId())
                .paymentType("subscription")
                .plan("free")
                .amount(0)
                .amountDisplay("$0")
                .currency("USD")
                .status("succeeded")
                .paidTime(LocalDateTime.now())
                .build();
    }

    /**
     * 获取用户活跃订阅
     */
    private Subscription getActiveSubscription(Long userId) {
        LambdaQueryWrapper<Subscription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Subscription::getUserId, userId)
                .eq(Subscription::getIsDelete, 0)
                .in(Subscription::getStatus, Arrays.asList("active", "trialing", "past_due", "canceled"))
                .orderByDesc(Subscription::getCreateTime)
                .last("LIMIT 1");
        return subscriptionMapper.selectOne(wrapper);
    }

    /**
     * 获取用户订阅
     */
    private Subscription getSubscriptionByUserId(Long userId) {
        LambdaQueryWrapper<Subscription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Subscription::getUserId, userId)
                .eq(Subscription::getIsDelete, 0)
                .orderByDesc(Subscription::getCreateTime)
                .last("LIMIT 1");
        return subscriptionMapper.selectOne(wrapper);
    }

    /**
     * 获取剩余免费分析次数
     */
    private int getRemainingFreeAnalyses(Long userId) {
        String key = FREE_ANALYSIS_QUOTA_KEY + userId;
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return 3; // 默认每天3次
        }
        return Integer.parseInt(value.toString());
    }

    /**
     * 构建订阅响应
     */
    private SubscriptionResponse buildSubscriptionResponse(Subscription subscription) {
        SubscriptionPlanResponse planInfo = PLANS.get(subscription.getPlan());
        String planName = planInfo != null ? planInfo.getName() : subscription.getPlan();

        return SubscriptionResponse.builder()
                .id(subscription.getId())
                .userId(subscription.getUserId())
                .plan(subscription.getPlan())
                .planName(planName)
                .status(subscription.getStatus())
                .statusDescription(getStatusDescription(subscription.getStatus()))
                .isTrial("trialing".equals(subscription.getStatus()))
                .trialEndTime(subscription.getTrialEndTime())
                .currentPeriodStart(subscription.getCurrentPeriodStart())
                .currentPeriodEnd(subscription.getCurrentPeriodEnd())
                .cancelAtPeriodEnd(subscription.getCancelAtPeriodEnd() != null && subscription.getCancelAtPeriodEnd() == 1)
                .canceledTime(subscription.getCanceledTime())
                .createTime(subscription.getCreateTime())
                .remainingAnalyses(getRemainingFreeAnalyses(subscription.getUserId()))
                .build();
    }

    /**
     * 构建支付响应
     */
    private PaymentResponse buildPaymentResponse(PaymentHistory ph) {
        SubscriptionPlanResponse planInfo = PLANS.get(ph.getPlan());
        String amountDisplay = planInfo != null ? planInfo.getPriceDisplay() :
                String.format("$%.2f", ph.getAmount() / 100.0);

        return PaymentResponse.builder()
                .id(ph.getId())
                .userId(ph.getUserId())
                .subscriptionId(ph.getSubscriptionId())
                .paymentType(ph.getPaymentType())
                .plan(ph.getPlan())
                .amount(ph.getAmount())
                .amountDisplay(amountDisplay)
                .currency(ph.getCurrency())
                .status(ph.getStatus())
                .failureMessage(ph.getFailureMessage())
                .paidTime(ph.getPaidTime())
                .createTime(ph.getCreateTime())
                .build();
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + String.format("%04d", new Random().nextInt(10000));
    }

    /**
     * 处理Checkout Session完成事件
     */
    private void handleCheckoutSessionCompleted(Event event) throws StripeException {
        Session session = (Session) event.getDataObjectDeserializer()
                .getObject().orElse(null);

        if (session == null) {
            log.warn("无法解析Checkout Session");
            return;
        }

        String customerId = session.getCustomer();
        String subscriptionId = session.getSubscription();
        String userId = extractUserIdFromSession(session);

        // 更新订单状态
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(Order::getStripeSessionId, session.getId());
        Order order = orderMapper.selectOne(orderWrapper);

        if (order != null) {
            order.setStatus("paid");
            order.setPaidAmount(order.getAmount());
            order.setPaidTime(LocalDateTime.now());
            order.setUpdateTime(LocalDateTime.now());
            orderMapper.updateById(order);
        }

        // 创建或更新订阅记录
        Subscription subscription = new Subscription();
        subscription.setUserId(userId);
        subscription.setStripeCustomerId(customerId);
        subscription.setStripeSubscriptionId(subscriptionId);
        subscription.setPlan(session.getMetadata().get("plan"));
        subscription.setStatus("active");
        subscription.setCurrentPeriodStart(LocalDateTime.now());
        subscription.setCurrentPeriodEnd(LocalDateTime.now().plusMonths(1));
        subscription.setCreateTime(LocalDateTime.now());
        subscription.setUpdateTime(LocalDateTime.now());
        subscription.setIsDelete(0);
        subscriptionMapper.insert(subscription);

        // 创建支付记录
        PaymentHistory payment = new PaymentHistory();
        payment.setUserId(userId);
        payment.setSubscriptionId(subscription.getId());
        payment.setStripePaymentIntentId(session.getPaymentIntent());
        payment.setPaymentType("subscription");
        payment.setPlan(subscription.getPlan());
        payment.setAmount(order != null ? order.getAmount() : 0);
        payment.setCurrency("USD");
        payment.setStatus("succeeded");
        payment.setPaidTime(LocalDateTime.now());
        payment.setCreateTime(LocalDateTime.now());
        payment.setUpdateTime(LocalDateTime.now());
        payment.setIsDelete(0);
        paymentHistoryMapper.insert(payment);

        log.info("处理Checkout完成: userId={}, sessionId={}", userId, session.getId());
    }

    /**
     * 处理发票支付成功事件
     */
    private void handleInvoicePaid(Event event) throws StripeException {
        Invoice invoice = (Invoice) event.getDataObjectDeserializer()
                .getObject().orElse(null);

        if (invoice == null) return;

        // 更新订阅状态
        String subscriptionId = invoice.getSubscription();
        if (subscriptionId != null) {
            LambdaQueryWrapper<Subscription> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Subscription::getStripeSubscriptionId, subscriptionId);
            Subscription subscription = subscriptionMapper.selectOne(wrapper);

            if (subscription != null) {
                subscription.setStatus("active");
                subscription.setCurrentPeriodStart(
                        LocalDateTime.ofInstant(invoice.getPeriodStart(), ZoneOffset.UTC));
                subscription.setCurrentPeriodEnd(
                        LocalDateTime.ofInstant(invoice.getPeriodEnd(), ZoneOffset.UTC));
                subscription.setUpdateTime(LocalDateTime.now());
                subscriptionMapper.updateById(subscription);
            }
        }

        log.info("处理发票支付成功: invoiceId={}", invoice.getId());
    }

    /**
     * 处理发票支付失败事件
     */
    private void handleInvoicePaymentFailed(Event event) throws StripeException {
        Invoice invoice = (Invoice) event.getDataObjectDeserializer()
                .getObject().orElse(null);

        if (invoice == null) return;

        String subscriptionId = invoice.getSubscription();
        if (subscriptionId != null) {
            LambdaQueryWrapper<Subscription> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Subscription::getStripeSubscriptionId, subscriptionId);
            Subscription subscription = subscriptionMapper.selectOne(wrapper);

            if (subscription != null) {
                subscription.setStatus("past_due");
                subscription.setUpdateTime(LocalDateTime.now());
                subscriptionMapper.updateById(subscription);
            }
        }

        // 创建失败记录
        PaymentHistory payment = new PaymentHistory();
        payment.setUserId(extractUserIdFromInvoice(invoice));
        payment.setStripePaymentIntentId(invoice.getPaymentIntent());
        payment.setPaymentType("subscription");
        payment.setAmount(invoice.getAmountDue());
        payment.setCurrency(invoice.getCurrency());
        payment.setStatus("failed");
        payment.setFailureMessage(invoice.getLastFinalizationError());
        payment.setCreateTime(LocalDateTime.now());
        payment.setUpdateTime(LocalDateTime.now());
        payment.setIsDelete(0);
        paymentHistoryMapper.insert(payment);

        log.info("处理发票支付失败: invoiceId={}", invoice.getId());
    }

    /**
     * 处理订阅删除事件
     */
    private void handleSubscriptionDeleted(Event event) throws StripeException {
        com.stripe.model.Subscription stripeSubscription =
                (com.stripe.model.Subscription) event.getDataObjectDeserializer()
                        .getObject().orElse(null);

        if (stripeSubscription == null) return;

        LambdaQueryWrapper<Subscription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Subscription::getStripeSubscriptionId, stripeSubscription.getId());
        Subscription subscription = subscriptionMapper.selectOne(wrapper);

        if (subscription != null) {
            subscription.setStatus("canceled");
            subscription.setCanceledTime(LocalDateTime.now());
            subscription.setUpdateTime(LocalDateTime.now());
            subscriptionMapper.updateById(subscription);
        }

        log.info("处理订阅删除: subscriptionId={}", stripeSubscription.getId());
    }

    /**
     * 从Session提取用户ID
     */
    private Long extractUserIdFromSession(Session session) {
        // 实际应该从session的metadata中获取userId
        return 1L; // 简化处理
    }

    /**
     * 从Invoice提取用户ID
     */
    private Long extractUserIdFromInvoice(Invoice invoice) {
        // 简化处理
        return 1L;
    }
}