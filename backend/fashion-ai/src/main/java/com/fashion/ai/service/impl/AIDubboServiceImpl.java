package com.fashion.ai.service.impl;

import com.fashion.common.R;
import com.fashion.common.dubbo.AIDubboService;
import com.fashion.ai.entity.AIUsageLog;
import com.fashion.ai.entity.AnalysisResult;
import com.fashion.ai.mapper.AIUsageLogMapper;
import com.fashion.ai.mapper.AnalysisResultMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * AI服务 Dubbo 实现
 * 提供跨服务的AI分析能力
 */
@Slf4j
@DubboService
@RequiredArgsConstructor
public class AIDubboServiceImpl implements AIDubboService {

    private final AnalysisResultMapper analysisResultMapper;
    private final AIUsageLogMapper aiUsageLogMapper;

    @Override
    public R<Object> getAnalysisResult(Long userId, String analysisType) {
        log.info("Dubbo调用: 获取分析结果, userId={}, analysisType={}", userId, analysisType);
        AnalysisResult result = analysisResultMapper.selectOne(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.<AnalysisResult>query()
                .eq(AnalysisResult::getUserId, userId)
                .eq(AnalysisResult::getAnalysisType, analysisType)
                .orderByDesc(AnalysisResult::getCreateTime));
        if (result != null) {
            return R.ok(result);
        }
        return R.fail("分析结果不存在");
    }

    @Override
    public R<Integer> getTodayAnalysisCount(Long userId) {
        log.info("Dubbo调用: 获取今日分析次数, userId={}", userId);
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        Long count = analysisResultMapper.selectCount(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.<AnalysisResult>query()
                .eq(AnalysisResult::getUserId, userId)
                .ge(AnalysisResult::getCreateTime, todayStart)
                .le(AnalysisResult::getCreateTime, todayEnd));
        return R.ok(count.intValue());
    }

    @Override
    public void recordUsageLog(Long userId, String usageType, String model, Integer totalTokens, Double cost) {
        log.info("Dubbo调用: 记录AI使用日志, userId={}, usageType={}, model={}", userId, usageType, model);
        AIUsageLog logEntry = AIUsageLog.builder()
                .userId(userId)
                .usageType(usageType)
                .model(model)
                .totalTokens(totalTokens)
                .cost(cost)
                .status("success")
                .build();
        aiUsageLogMapper.insert(logEntry);
    }
}