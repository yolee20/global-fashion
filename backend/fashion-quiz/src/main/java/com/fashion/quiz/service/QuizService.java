package com.fashion.quiz.service;

import com.fashion.quiz.dto.request.CompleteQuizRequest;
import com.fashion.quiz.dto.request.StartQuizRequest;
import com.fashion.quiz.dto.request.SubmitAnswerRequest;
import com.fashion.quiz.dto.response.QuizResultResponse;
import com.fashion.quiz.dto.response.StartQuizResponse;

/**
 * Quiz服务接口
 * 定义Quiz流程的业务方法
 *
 * @author Fashion Team
 */
public interface QuizService {

    /**
     * 开始一个新的Quiz流程
     *
     * @param userId  用户ID
     * @param request 开始Quiz请求
     * @return 开始Quiz响应，包含Quiz结果ID和第一个问题
     */
    StartQuizResponse startQuiz(Long userId, StartQuizRequest request);

    /**
     * 提交Quiz答案
     *
     * @param userId  用户ID
     * @param request 提交答案请求
     * @return 更新后的Quiz结果
     */
    QuizResultResponse submitAnswer(Long userId, SubmitAnswerRequest request);

    /**
     * 完成Quiz流程
     *
     * @param userId  用户ID
     * @param request 完成Quiz请求
     * @return 完成的Quiz结果
     */
    QuizResultResponse completeQuiz(Long userId, CompleteQuizRequest request);

    /**
     * 获取Quiz结果
     *
     * @param userId     用户ID
     * @param quizResultId Quiz结果ID
     * @return Quiz结果详情
     */
    QuizResultResponse getQuizResult(Long userId, Long quizResultId);

    /**
     * 获取用户Quiz历史记录
     *
     * @param userId 用户ID
     * @param page   页码
     * @param size   每页大小
     * @return Quiz结果分页列表
     */
    Object getQuizHistory(Long userId, int page, int size);

    /**
     * 获取Quiz进度
     *
     * @param userId  用户ID
     * @param quizType Quiz类型
     * @return 当前Quiz进度
     */
    QuizResultResponse getQuizProgress(Long userId, String quizType);
}