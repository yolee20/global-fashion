package com.fashion.common.dubbo;

import com.fashion.common.R;

/**
 * 订单服务 Dubbo 接口
 * 提供跨服务的订阅和支付查询能力
 */
public interface OrderDubboService {

    /**
     * 获取用户当前订阅信息
     *
     * @param userId 用户ID
     * @return 订阅信息
     */
    R<Object> getCurrentSubscription(Long userId);

    /**
     * 检查用户是否有有效订阅
     *
     * @param userId 用户ID
     * @return 是否有有效订阅
     */
    R<Boolean> hasValidSubscription(Long userId);

    /**
     * 获取订阅方案详情
     *
     * @param plan 方案名称
     * @return 方案详情
     */
    R<Object> getSubscriptionPlan(String plan);

    /**
     * 获取用户的分析次数限制
     *
     * @param userId 用户ID
     * @return 每日分析次数限制
     */
    R<Integer> getDailyAnalysisLimit(Long userId);
}