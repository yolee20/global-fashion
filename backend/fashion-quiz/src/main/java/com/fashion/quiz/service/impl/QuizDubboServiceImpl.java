package com.fashion.quiz.service.impl;

import com.fashion.common.R;
import com.fashion.common.dubbo.QuizDubboService;
import com.fashion.quiz.entity.QuizResult;
import com.fashion.quiz.mapper.QuizResultMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

/**
 * Quiz服务 Dubbo 实现
 * 提供跨服务的Quiz数据查询能力
 */
@Slf4j
@DubboService
@RequiredArgsConstructor
public class QuizDubboServiceImpl implements QuizDubboService {

    private final QuizResultMapper quizResultMapper;

    @Override
    public R<Object> getQuizResult(Long userId, String quizType) {
        log.info("Dubbo调用: 获取Quiz结果, userId={}, quizType={}", userId, quizType);
        QuizResult quizResult = quizResultMapper.selectOne(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.<QuizResult>query()
                .eq(QuizResult::getUserId, userId)
                .eq(QuizResult::getQuizType, quizType)
                .eq(QuizResult::getStatus, "completed")
                .orderByDesc(QuizResult::getCompletedTime));
        if (quizResult != null) {
            return R.ok(quizResult);
        }
        return R.fail("Quiz结果不存在");
    }

    @Override
    public R<Boolean> isQuizCompleted(Long userId, String quizType) {
        log.info("Dubbo调用: 检查Quiz是否完成, userId={}, quizType={}", userId, quizType);
        Long count = quizResultMapper.selectCount(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.<QuizResult>query()
                .eq(QuizResult::getUserId, userId)
                .eq(QuizResult::getQuizType, quizType)
                .eq(QuizResult::getStatus, "completed"));
        return R.ok(count > 0);
    }

    @Override
    public R<String> getUserBodyType(Long userId) {
        log.info("Dubbo调用: 获取用户体型类型, userId={}", userId);
        QuizResult quizResult = quizResultMapper.selectOne(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.<QuizResult>query()
                .eq(QuizResult::getUserId, userId)
                .eq(QuizResult::getQuizType, "body_type")
                .eq(QuizResult::getStatus, "completed")
                .orderByDesc(QuizResult::getCompletedTime));
        if (quizResult != null && quizResult.getResult() != null) {
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                com.fasterxml.jackson.databind.JsonNode root = mapper.readTree(quizResult.getResult());
                String bodyType = root.has("bodyType") ? root.get("bodyType").asText() : null;
                return R.ok(bodyType);
            } catch (Exception e) {
                log.error("解析体型结果失败", e);
            }
        }
        return R.fail("体型信息不存在");
    }

    @Override
    public R<String> getUserStylePreference(Long userId) {
        log.info("Dubbo调用: 获取用户风格偏好, userId={}", userId);
        QuizResult quizResult = quizResultMapper.selectOne(com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper.<QuizResult>query()
                .eq(QuizResult::getUserId, userId)
                .eq(QuizResult::getQuizType, "style")
                .eq(QuizResult::getStatus, "completed")
                .orderByDesc(QuizResult::getCompletedTime));
        if (quizResult != null) {
            return R.ok(quizResult.getResult());
        }
        return R.fail("风格偏好不存在");
    }
}