package com.fashion.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fashion.ai.dto.request.AnalyzeImageRequest;
import com.fashion.ai.dto.request.ChatRequest;
import com.fashion.ai.dto.request.OutfitRecommendationRequest;
import com.fashion.ai.dto.response.*;
import com.fashion.ai.entity.AIUsageLog;
import com.fashion.ai.entity.AnalysisResult;
import com.fashion.ai.mapper.AIUsageLogMapper;
import com.fashion.ai.mapper.AnalysisResultMapper;
import com.fashion.ai.service.AIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * AI服务实现类
 * 实现GPT-4V图像分析和穿搭推荐的核心业务逻辑
 *
 * @author Fashion Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AIServiceImpl implements AIService {

    private final AnalysisResultMapper analysisResultMapper;
    private final AIUsageLogMapper aiUsageLogMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    private static final String ANALYSIS_CACHE_KEY = "analysis:cache:";
    private static final String CONVERSATION_KEY = "ai:conversation:";

    @Override
    @Transactional
    public AnalysisResultResponse analyzeImage(Long userId, AnalyzeImageRequest request) {
        long startTime = System.currentTimeMillis();

        try {
            // 构建分析提示词
            String prompt = buildAnalysisPrompt(request);

            // 模拟调用GPT-4V进行图像分析
            // 实际项目中应使用Spring AI的ImageModel或ChatClient
            Map<String, Object> analysisResult = performAIAnalysis(request.getImageUrl(), prompt);

            // 计算分析置信度
            BigDecimal score = calculateConfidenceScore(analysisResult);

            // 保存分析结果
            AnalysisResult result = new AnalysisResult();
            result.setUserId(userId);
            result.setImageUrl(request.getImageUrl());
            result.setImageType(request.getImageType());
            result.setAnalysisType(request.getAnalysisType());
            result.setResult(toJson(analysisResult));
            result.setBodyType((String) analysisResult.get("bodyType"));
            result.setScore(score);
            result.setCreateTime(LocalDateTime.now());
            result.setUpdateTime(LocalDateTime.now());
            result.setIsDelete(0);

            analysisResultMapper.insert(result);

            // 记录AI使用日志
            long duration = System.currentTimeMillis() - startTime;
            recordUsageLog(userId, result.getId(), "gpt-4o", "vision", 0, 0, 0, duration, "success", null);

            log.info("图像分析完成: userId={}, analysisResultId={}, duration={}ms",
                    userId, result.getId(), duration);

            return buildAnalysisResultResponse(result, analysisResult);

        } catch (Exception e) {
            log.error("图像分析失败: userId={}, error={}", userId, e.getMessage(), e);

            // 记录失败日志
            long duration = System.currentTimeMillis() - startTime;
            recordUsageLog(userId, null, "gpt-4o", "vision", 0, 0, 0, duration, "failed", e.getMessage());

            throw new RuntimeException("图像分析失败: " + e.getMessage(), e);
        }
    }

    @Override
    public AnalysisResultResponse getAnalysisResult(Long userId, Long analysisResultId) {
        AnalysisResult result = analysisResultMapper.selectById(analysisResultId);
        if (result == null) {
            throw new RuntimeException("分析结果不存在");
        }

        if (!result.getUserId().equals(userId)) {
            throw new RuntimeException("无权访问此分析结果");
        }

        Map<String, Object> detail;
        if (result.getResult() != null) {
            try {
                detail = fromJson(result.getResult(), new TypeReference<Map<String, Object>>() {});
            } catch (Exception e) {
                detail = new HashMap<>();
            }
        } else {
            detail = new HashMap<>();
        }

        return buildAnalysisResultResponse(result, detail);
    }

    @Override
    public Object getAnalysisHistory(Long userId, int page, int size) {
        Page<AnalysisResult> pageResult = new Page<>(page, size);
        LambdaQueryWrapper<AnalysisResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnalysisResult::getUserId, userId)
                .eq(AnalysisResult::getIsDelete, 0)
                .orderByDesc(AnalysisResult::getCreateTime);

        Page<AnalysisResult> resultPage = analysisResultMapper.selectPage(pageResult, wrapper);

        List<AnalysisResultResponse> responses = new ArrayList<>();
        for (AnalysisResult ar : resultPage.getRecords()) {
            Map<String, Object> detail = new HashMap<>();
            if (ar.getResult() != null) {
                try {
                    detail = fromJson(ar.getResult(), new TypeReference<Map<String, Object>>() {});
                } catch (Exception e) {
                    log.warn("解析分析结果失败: {}", e.getMessage());
                }
            }
            responses.add(buildAnalysisResultResponse(ar, detail));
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
    public OutfitRecommendationResponse getOutfitRecommendation(Long userId, OutfitRecommendationRequest request) {
        log.info("生成穿搭推荐: userId={}, bodyType={}, scene={}",
                userId, request.getBodyType(), request.getScene());

        // 构建推荐提示词
        String prompt = buildRecommendationPrompt(request);

        // 模拟调用GPT-4生成穿搭推荐
        // 实际项目中应使用Spring AI的ChatClient
        List<OutfitRecommendationResponse.OutfitItem> outfits = generateOutfitRecommendations(request);

        String advice = generateAdvice(request);

        return OutfitRecommendationResponse.builder()
                .recommendationId(UUID.randomUUID().toString())
                .scene(request.getScene())
                .outfits(outfits)
                .advice(advice)
                .generatedAt(LocalDateTime.now().toString())
                .build();
    }

    @Override
    public ChatResponse chat(Long userId, ChatRequest request) {
        log.info("AI聊天: userId={}, message={}", userId, request.getMessage());

        // 获取对话历史
        String conversationId = request.getConversationId();
        if (conversationId == null) {
            conversationId = UUID.randomUUID().toString();
        }

        // 模拟调用GPT-4进行对话
        // 实际项目中应使用Spring AI的ChatClient维护对话上下文
        String reply = generateChatReply(request.getMessage());

        // 生成建议回复
        List<String> suggestedReplies = generateSuggestedReplies(request.getMessage());

        return ChatResponse.builder()
                .message(reply)
                .conversationId(conversationId)
                .messageId(UUID.randomUUID().toString())
                .suggestedReplies(suggestedReplies)
                .build();
    }

    /**
     * 构建图像分析提示词
     */
    private String buildAnalysisPrompt(AnalyzeImageRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are a professional fashion stylist and body analysis expert. ");

        if ("body".equals(request.getAnalysisType())) {
            prompt.append("Please analyze the person's body type from the uploaded image. ");
            prompt.append("Consider factors like shoulder width, waist, hips, and overall silhouette. ");
            prompt.append("Classify the body type into one of these categories: ");
            prompt.append("Apple, Pear, Hourglass, Rectangle, or Inverted Triangle. ");
            prompt.append("Also provide body proportion analysis and fashion recommendations.");
        } else if ("outfit".equals(request.getAnalysisType())) {
            prompt.append("Please analyze the outfit in the uploaded image. ");
            prompt.append("Evaluate the style, fit, color coordination, and overall appearance. ");
            prompt.append("Provide suggestions for improvement if needed.");
        }

        return prompt.toString();
    }

    /**
     * 构建穿搭推荐提示词
     */
    private String buildRecommendationPrompt(OutfitRecommendationRequest request) {
        return String.format(
                "作为专业的时尚造型师，请根据以下信息为用户推荐穿搭：\n" +
                        "体型：%s\n" +
                        "风格偏好：%s\n" +
                        "场景：%s\n" +
                        "颜色偏好：%s\n" +
                        "季节：%s\n" +
                        "请给出具体的穿搭建议和搭配方案。",
                request.getBodyType(),
                request.getStylePreference(),
                request.getScene(),
                request.getColorPreference(),
                request.getSeason()
        );
    }

    /**
     * 执行AI图像分析
     * 实际项目中应调用GPT-4V API
     */
    private Map<String, Object> performAIAnalysis(String imageUrl, String prompt) {
        // 模拟AI分析结果
        // 实际项目中应使用Spring AI的ImageAnalysisModel或ChatClient with Vision
        Map<String, Object> result = new HashMap<>();

        result.put("bodyType", "Hourglass");
        result.put("bodyProportion", Map.of(
                "shoulderWidth", "normal",
                "waistWidth", "narrow",
                "hipWidth", "normal",
                "heightRatio", "balanced",
                "legBodyRatio", "0.52"
        ));
        result.put("strengthsAdvice", "您的身材比例均衡，适合多种服装版型。腰部线条明显，建议选择能突出腰线的服装。");
        result.put("improvementAdvice", "可以通过适当的服装版型来进一步优化整体比例效果。");
        result.put("recommendedSilhouettes", Arrays.asList("A字裙", "收腰连衣裙", "高腰裤"));
        result.put("recommendedColors", Arrays.asList("深蓝色", "酒红色", "墨绿色"));

        return result;
    }

    /**
     * 计算分析置信度
     */
    private BigDecimal calculateConfidenceScore(Map<String, Object> analysisResult) {
        // 模拟计算置信度
        // 实际项目中应根据AI返回的置信度计算
        return new BigDecimal("0.85");
    }

    /**
     * 生成穿搭推荐
     */
    private List<OutfitRecommendationResponse.OutfitItem> generateOutfitRecommendations(OutfitRecommendationRequest request) {
        List<OutfitRecommendationResponse.OutfitItem> outfits = new ArrayList<>();

        switch (request.getScene()) {
            case "daily":
                outfits.add(OutfitRecommendationResponse.OutfitItem.builder()
                        .name("休闲T恤")
                        .category("上衣")
                        .color("白色")
                        .tags(Arrays.asList("休闲", "舒适"))
                        .priceRange("$20-$50")
                        .build());
                outfits.add(OutfitRecommendationResponse.OutfitItem.builder()
                        .name("牛仔裤")
                        .category("下装")
                        .color("深蓝色")
                        .tags(Arrays.asList("经典", "百搭"))
                        .priceRange("$40-$80")
                        .build());
                outfits.add(OutfitRecommendationResponse.OutfitItem.builder()
                        .name("运动鞋")
                        .category("鞋子")
                        .color("白色")
                        .tags(Arrays.asList("舒适", "休闲"))
                        .priceRange("$60-$120")
                        .build());
                break;

            case "work":
                outfits.add(OutfitRecommendationResponse.OutfitItem.builder()
                        .name("简约衬衫")
                        .category("上衣")
                        .color("浅蓝色")
                        .tags(Arrays.asList("职业", "干练"))
                        .priceRange("$50-$100")
                        .build());
                outfits.add(OutfitRecommendationResponse.OutfitItem.builder()
                        .name("西装裤")
                        .category("下装")
                        .color("黑色")
                        .tags(Arrays.asList("正式", "专业"))
                        .priceRange("$60-$120")
                        .build());
                outfits.add(OutfitRecommendationResponse.OutfitItem.builder()
                        .name("乐福鞋")
                        .category("鞋子")
                        .color("棕色")
                        .tags(Arrays.asList("商务", "舒适"))
                        .priceRange("$80-$150")
                        .build());
                break;

            case "date":
                outfits.add(OutfitRecommendationResponse.OutfitItem.builder()
                        .name("小黑裙")
                        .category("连衣裙")
                        .color("黑色")
                        .tags(Arrays.asList("优雅", "性感"))
                        .priceRange("$80-$200")
                        .build());
                outfits.add(OutfitRecommendationResponse.OutfitItem.builder()
                        .name("高跟鞋")
                        .category("鞋子")
                        .color("黑色")
                        .tags(Arrays.asList("优雅", "增高"))
                        .priceRange("$100-$250")
                        .build());
                outfits.add(OutfitRecommendationResponse.OutfitItem.builder()
                        .name("手拿包")
                        .category("配饰")
                        .color("金色")
                        .tags(Arrays.asList("精致", "时尚"))
                        .priceRange("$50-$150")
                        .build());
                break;
        }

        return outfits;
    }

    /**
     * 生成穿搭建议
     */
    private String generateAdvice(OutfitRecommendationRequest request) {
        StringBuilder advice = new StringBuilder();
        advice.append("根据您的").append(request.getBodyType()).append("型身材，");
        advice.append("在").append(request.getScene()).append("场景下，");
        advice.append("建议选择能够突出身材优势的服装版型。");

        if ("hourglass".equals(request.getBodyType()) || "rectangle".equals(request.getBodyType())) {
            advice.append("您的身材适合选择收腰设计的服装，以突出身体曲线。");
        }

        return advice.toString();
    }

    /**
     * 生成聊天回复
     */
    private String generateChatReply(String userMessage) {
        // 模拟AI对话回复
        if (userMessage.contains("颜色") || userMessage.contains("color")) {
            return "根据您的肤色和体型，我推荐您尝试以下颜色：\n\n" +
                    "1. 深蓝色 - 显瘦且显得气质优雅\n" +
                    "2. 酒红色 - 增添女人味，适合秋冬\n" +
                    "3. 墨绿色 - 独特且显白\n\n" +
                    "建议避免过于鲜艳的荧光色，可能会显得肤色不均。";
        } else if (userMessage.contains("搭配") || userMessage.contains("match")) {
            return "关于搭配，我给您一些建议：\n\n" +
                    "1. 同色系搭配 - 简约高级，适合职场\n" +
                    "2. 对比色搭配 - 时尚感强，适合休闲\n" +
                    "3. 中性色+一点亮色 - 平衡且吸睛\n\n" +
                    "请问您具体想了解哪个场景的搭配呢？";
        } else {
            return "感谢您的提问！作为您的时尚助理，我可以帮您：\n\n" +
                    "• 分析您的体型和肤色\n" +
                    "• 推荐适合您的穿搭风格\n" +
                    "• 解答颜色搭配问题\n" +
                    "• 提供特定场合的着装建议\n\n" +
                    "请告诉我您想了解的具体内容！";
        }
    }

    /**
     * 生成建议回复
     */
    private List<String> generateSuggestedReplies(String userMessage) {
        List<String> suggestions = new ArrayList<>();
        suggestions.add("我适合什么颜色的衣服？");
        suggestions.add("帮我推荐一套日常穿搭");
        suggestions.add("约会穿什么比较好？");
        return suggestions;
    }

    /**
     * 记录AI使用日志
     */
    private void recordUsageLog(Long userId, Long analysisResultId, String model, String callType,
                                int inputTokens, int outputTokens, int cost, long duration,
                                String status, String errorMessage) {
        AIUsageLog usageLog = new AIUsageLog();
        usageLog.setUserId(userId);
        usageLog.setAnalysisResultId(analysisResultId);
        usageLog.setModel(model);
        usageLog.setCallType(callType);
        usageLog.setInputTokens(inputTokens);
        usageLog.setOutputTokens(outputTokens);
        usageLog.setCost(cost);
        usageLog.setDuration(duration);
        usageLog.setStatus(status);
        usageLog.setErrorMessage(errorMessage);
        usageLog.setCreateTime(LocalDateTime.now());

        aiUsageLogMapper.insert(usageLog);
    }

    /**
     * 构建分析结果响应
     */
    private AnalysisResultResponse buildAnalysisResultResponse(AnalysisResult result, Map<String, Object> detail) {
        AnalysisResultResponse.AnalysisDetail analysisDetail = null;

        if (detail != null && !detail.isEmpty()) {
            Map<String, Object> bodyProportionMap = (Map<String, Object>) detail.get("bodyProportion");
            AnalysisResultResponse.BodyProportion bodyProportion = null;

            if (bodyProportionMap != null) {
                bodyProportion = AnalysisResultResponse.BodyProportion.builder()
                        .shoulderWidth((String) bodyProportionMap.get("shoulderWidth"))
                        .waistWidth((String) bodyProportionMap.get("waistWidth"))
                        .hipWidth((String) bodyProportionMap.get("hipWidth"))
                        .heightRatio((String) bodyProportionMap.get("heightRatio"))
                        .legBodyRatio((String) bodyProportionMap.get("legBodyRatio"))
                        .build();
            }

            analysisDetail = AnalysisResultResponse.AnalysisDetail.builder()
                    .bodyProportion(bodyProportion)
                    .strengthsAdvice((String) detail.get("strengthsAdvice"))
                    .improvementAdvice((String) detail.get("improvementAdvice"))
                    .recommendedSilhouettes((List<String>) detail.get("recommendedSilhouettes"))
                    .recommendedColors((List<String>) detail.get("recommendedColors"))
                    .build();
        }

        return AnalysisResultResponse.builder()
                .id(result.getId())
                .userId(result.getUserId())
                .imageType(result.getImageType())
                .analysisType(result.getAnalysisType())
                .bodyType(result.getBodyType())
                .score(result.getScore())
                .detail(analysisDetail)
                .createTime(result.getCreateTime())
                .build();
    }

    /**
     * JSON序列化
     */
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("JSON序列化失败", e);
            return null;
        }
    }

    /**
     * JSON反序列化
     */
    private <T> T fromJson(String json, TypeReference<T> typeRef) throws JsonProcessingException {
        return objectMapper.readValue(json, typeRef);
    }
}