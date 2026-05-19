package com.fashion.common.dubbo;

import com.fashion.common.R;

/**
 * AI服务 Dubbo 接口
 * 提供跨服务的AI分析能力
 */
public interface AIDubboService {

    /**
     * 获取用户的分析结果
     *
     * @param userId 用户ID
     * @param analysisType 分析类型
     * @return 分析结果
     */
    R<Object> getAnalysisResult(Long userId, String analysisType);

    /**
     * 检查用户今日分析次数
     *
     * @param userId 用户ID
     * @return 今日分析次数
     */
    R<Integer> getTodayAnalysisCount(Long userId);

    /**
     * 记录AI使用日志
     *
     * @param userId 用户ID
     * @param usageType 使用类型
     * @param model 模型名称
     * @param totalTokens 总token数
     * @param cost 费用
     */
    void recordUsageLog(Long userId, String usageType, String model, Integer totalTokens, Double cost);
}