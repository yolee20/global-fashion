package com.fashion.ai.controller;

import com.fashion.common.result.R;
import com.fashion.ai.dto.request.AnalyzeImageRequest;
import com.fashion.ai.dto.request.ChatRequest;
import com.fashion.ai.dto.request.OutfitRecommendationRequest;
import com.fashion.ai.dto.response.AnalysisResultResponse;
import com.fashion.ai.dto.response.ChatResponse;
import com.fashion.ai.dto.response.OutfitRecommendationResponse;
import com.fashion.ai.service.AIService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * AI控制器
 * 提供AI图像分析和穿搭推荐的RESTful API接口
 *
 * @author Fashion Team
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
@Tag(name = "AI分析接口", description = "GPT-4V图像分析、穿搭推荐、时尚聊天")
public class AIController {

    private final AIService aiService;

    /**
     * 健康检查接口
     * 用于服务监控
     *
     * @return 健康状态
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查服务是否正常运行")
    public R<String> health() {
        return R.ok("AI服务运行正常", "OK");
    }

    /**
     * 上传图片进行AI分析
     * 使用GPT-4V对用户上传的图片进行AI分析，返回体型分析或穿搭分析结果
     *
     * @param userId  用户ID（从请求头X-User-Id获取）
     * @param request 图片分析请求
     * @return AI分析结果
     */
    @PostMapping("/analyze")
    @Operation(summary = "图像分析", description = "使用AI分析用户上传的图片，返回体型分析或穿搭分析结果")
    @ResponseStatus(HttpStatus.CREATED)
    public R<AnalysisResultResponse> analyzeImage(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody AnalyzeImageRequest request) {
        log.info("图像分析请求: userId={}, imageType={}, analysisType={}",
                userId, request.getImageType(), request.getAnalysisType());
        return R.ok("分析完成", aiService.analyzeImage(userId, request));
    }

    /**
     * 获取分析结果
     * 根据分析结果ID获取详细的AI分析结果
     *
     * @param userId 用户ID
     * @param id     分析结果ID
     * @return 分析结果详情
     */
    @GetMapping("/result/{id}")
    @Operation(summary = "获取分析结果", description = "根据分析结果ID获取详细信息")
    public R<AnalysisResultResponse> getAnalysisResult(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Parameter(description = "分析结果ID", required = true)
            @PathVariable("id") Long id) {
        log.info("获取分析结果: userId={}, analysisResultId={}", userId, id);
        return R.ok(aiService.getAnalysisResult(userId, id));
    }

    /**
     * 获取分析历史
     * 获取用户所有AI分析的历史记录
     *
     * @param userId 用户ID
     * @param page   页码（默认1）
     * @param size   每页大小（默认10）
     * @return 分析历史分页列表
     */
    @GetMapping("/history")
    @Operation(summary = "获取分析历史", description = "获取用户所有AI分析的历史记录")
    public R<Object> getAnalysisHistory(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Parameter(description = "页码", example = "1")
            @RequestParam(value = "page", defaultValue = "1") int page,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(value = "size", defaultValue = "10") int size) {
        log.info("获取分析历史: userId={}, page={}, size={}", userId, page, size);
        return R.ok(aiService.getAnalysisHistory(userId, page, size));
    }

    /**
     * 获取穿搭推荐
     * 根据用户画像和场景获取个性化穿搭推荐
     *
     * @param userId  用户ID
     * @param request 穿搭推荐请求
     * @return 穿搭推荐结果
     */
    @PostMapping("/recommend")
    @Operation(summary = "穿搭推荐", description = "根据用户画像和场景获取个性化穿搭推荐")
    public R<OutfitRecommendationResponse> getOutfitRecommendation(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody OutfitRecommendationRequest request) {
        log.info("穿搭推荐请求: userId={}, bodyType={}, scene={}",
                userId, request.getBodyType(), request.getScene());
        return R.ok("推荐生成成功", aiService.getOutfitRecommendation(userId, request));
    }

    /**
     * AI时尚聊天
     * 与AI进行时尚相关的对话，获取时尚建议
     *
     * @param userId  用户ID
     * @param request 聊天请求
     * @return AI回复
     */
    @PostMapping("/chat")
    @Operation(summary = "AI时尚聊天", description = "与AI进行时尚相关的对话，获取时尚建议")
    public R<ChatResponse> chat(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody ChatRequest request) {
        log.info("AI聊天请求: userId={}, message={}", userId, request.getMessage());
        return R.ok(aiService.chat(userId, request));
    }
}