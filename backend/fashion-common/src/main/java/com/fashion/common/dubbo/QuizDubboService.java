package com.fashion.common.dubbo;

import com.fashion.common.R;

/**
 * Quiz服务 Dubbo 接口
 * 提供跨服务的Quiz数据查询能力
 */
public interface QuizDubboService {

    /**
     * 获取用户的Quiz结果
     *
     * @param userId 用户ID
     * @param quizType Quiz类型
     * @return Quiz结果
     */
    R<Object> getQuizResult(Long userId, String quizType);

    /**
     * 检查用户是否完成了指定类型的Quiz
     *
     * @param userId 用户ID
     * @param quizType Quiz类型
     * @return 是否完成
     */
    R<Boolean> isQuizCompleted(Long userId, String quizType);

    /**
     * 获取用户的体型类型
     *
     * @param userId 用户ID
     * @return 体型类型
     */
    R<String> getUserBodyType(Long userId);

    /**
     * 获取用户的风格偏好
     *
     * @param userId 用户ID
     * @return 风格偏好JSON
     */
    R<String> getUserStylePreference(Long userId);
}