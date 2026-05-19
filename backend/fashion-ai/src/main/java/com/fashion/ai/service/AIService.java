package com.fashion.ai.service;

import com.fashion.ai.dto.request.AnalyzeImageRequest;
import com.fashion.ai.dto.request.ChatRequest;
import com.fashion.ai.dto.request.OutfitRecommendationRequest;
import com.fashion.ai.dto.response.AnalysisResultResponse;
import com.fashion.ai.dto.response.ChatResponse;
import com.fashion.ai.dto.response.OutfitRecommendationResponse;

/**
 * AI服务接口
 * 定义AI分析的核心业务方法
 *
 * @author Fashion Team
 */
public interface AIService {

    /**
     * 分析图片
     * 使用GPT-4V对用户上传的图片进行AI分析
     *
     * @param userId  用户ID
     * @param request 图片分析请求
     * @return 分析结果
     */
    AnalysisResultResponse analyzeImage(Long userId, AnalyzeImageRequest request);

    /**
     * 获取分析结果
     * 根据分析结果ID获取详细的分析结果
     *
     * @param userId          用户ID
     * @param analysisResultId 分析结果ID
     * @return 分析结果详情
     */
    AnalysisResultResponse getAnalysisResult(Long userId, Long analysisResultId);

    /**
     * 获取分析历史
     * 获取用户所有分析的历史记录
     *
     * @param userId 用户ID
     * @param page   页码
     * @param size   每页大小
     * @return 分析历史分页列表
     */
    Object getAnalysisHistory(Long userId, int page, int size);

    /**
     * 获取穿搭推荐
     * 根据用户画像和场景获取个性化穿搭推荐
     *
     * @param userId  用户ID
     * @param request 穿搭推荐请求
     * @return 穿搭推荐结果
     */
    OutfitRecommendationResponse getOutfitRecommendation(Long userId, OutfitRecommendationRequest request);

    /**
     * 聊天
     * 与AI进行时尚相关的对话
     *
     * @param userId  用户ID
     * @param request 聊天请求
     * @return AI回复
     */
    ChatResponse chat(Long userId, ChatRequest request);
}