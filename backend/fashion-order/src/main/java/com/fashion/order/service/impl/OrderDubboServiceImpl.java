package com.fashion.order.service.impl;

import com.fashion.common.R;
import com.fashion.common.dubbo.OrderDubboService;
import com.fashion.order.dto.response.SubscriptionPlanResponse;
import com.fashion.order.entity.Subscription;
import com.fashion.order.mapper.SubscriptionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 订单服务 Dubbo 实现
 * 提供跨服务的订阅和支付查询能力
 */
@Slf4j
@DubboService
@RequiredArgsConstructor
public class OrderDubboServiceImpl implements OrderDubboService {

    private final SubscriptionMapper subscriptionMapper;

    @Override
    public R<Object> getCurrentSubscription(Long userId) {
        log.info("Dubbo调用: 获取当前订阅, userId={}", userId);
        Subscription subscription = subscriptionMapper.selectOne(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.<Subscription>query()
                .eq(Subscription::getUserId, userId)
                .eq(Subscription::getStatus, "active")
                .orderByDesc(Subscription::getCreateTime));
        if (subscription != null) {
            return R.ok(subscription);
        }
        return R.fail("未找到有效订阅");
    }

    @Override
    public R<Boolean> hasValidSubscription(Long userId) {
        log.info("Dubbo调用: 检查是否有有效订阅, userId={}", userId);
        Long count = subscriptionMapper.selectCount(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.<Subscription>query()
                .eq(Subscription::getUserId, userId)
                .eq(Subscription::getStatus, "active"));
        return R.ok(count > 0);
    }

    @Override
    public R<Object> getSubscriptionPlan(String plan) {
        log.info("Dubbo调用: 获取订阅方案, plan={}", plan);
        List<SubscriptionPlanResponse> plans = getSubscriptionPlans();
        return plans.stream()
                .filter(p -> p.getPlan().equals(plan))
                .findFirst()
                .map(R::ok)
                .orElse(R.fail("方案不存在"));
    }

    @Override
    public R<Integer> getDailyAnalysisLimit(Long userId) {
        log.info("Dubbo调用: 获取每日分析限制, userId={}", userId);
        Subscription subscription = subscriptionMapper.selectOne(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.<Subscription>query()
                .eq(Subscription::getUserId, userId)
                .eq(Subscription::getStatus, "active")
                .orderByDesc(Subscription::getCreateTime));
        
        if (subscription != null) {
            return switch (subscription.getPlan()) {
                case "premium_yearly" -> R.ok(100);
                case "premium_monthly" -> R.ok(30);
                default -> R.ok(3);
            };
        }
        return R.ok(3);
    }

    private List<SubscriptionPlanResponse> getSubscriptionPlans() {
        return Arrays.asList(
                SubscriptionPlanResponse.builder()
                        .plan("free")
                        .name("Free")
                        .price(0)
                        .currency("USD")
                        .billingPeriod("lifetime")
                        .description("基础功能，每日3次分析")
                        .dailyAnalysisLimit(3)
                        .features(List.of("基础体型分析", "风格推荐", "3次/日分析"))
                        .build(),
                SubscriptionPlanResponse.builder()
                        .plan("premium_monthly")
                        .name("Premium Monthly")
                        .price(999)
                        .currency("USD")
                        .billingPeriod("monthly")
                        .description("月度订阅，无限分析")
                        .dailyAnalysisLimit(30)
                        .features(List.of("无限体型分析", "个性化穿搭推荐", "AI时尚顾问", "优先客服"))
                        .build(),
                SubscriptionPlanResponse.builder()
                        .plan("premium_yearly")
                        .name("Premium Yearly")
                        .price(7999)
                        .currency("USD")
                        .billingPeriod("yearly")
                        .description("年度订阅，全部功能")
                        .dailyAnalysisLimit(100)
                        .features(List.of("全部高级功能", "专属时尚顾问", "会员专属折扣", "优先更新体验"))
                        .build()
        );
    }
}