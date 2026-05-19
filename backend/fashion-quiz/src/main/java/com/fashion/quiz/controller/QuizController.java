package com.fashion.quiz.controller;

import com.fashion.common.result.R;
import com.fashion.quiz.dto.request.CompleteQuizRequest;
import com.fashion.quiz.dto.request.StartQuizRequest;
import com.fashion.quiz.dto.request.SubmitAnswerRequest;
import com.fashion.quiz.dto.response.QuizResultResponse;
import com.fashion.quiz.dto.response.StartQuizResponse;
import com.fashion.quiz.service.QuizService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Quiz控制器
 * 提供Quiz流程的RESTful API接口
 *
 * @author Fashion Team
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/quiz")
@RequiredArgsConstructor
@Tag(name = "Quiz接口", description = "体型识别、风格偏好、穿搭场景Quiz流程")
public class QuizController {

    private final QuizService quizService;

    /**
     * 健康检查接口
     * 用于服务监控
     *
     * @return 健康状态
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查服务是否正常运行")
    public R<String> health() {
        return R.ok("Quiz服务运行正常", "OK");
    }

    /**
     * 开始Quiz
     * 创建一个新的Quiz流程，返回第一个问题
     *
     * @param userId  用户ID（从请求头X-User-Id获取）
     * @param request 开始Quiz请求
     * @return 新创建的Quiz信息，包含Quiz结果ID和第一个问题
     */
    @PostMapping("/start")
    @Operation(summary = "开始Quiz", description = "创建一个新的Quiz流程，返回第一个问题")
    @ResponseStatus(HttpStatus.CREATED)
    public R<StartQuizResponse> startQuiz(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody StartQuizRequest request) {
        log.info("开始Quiz: userId={}, quizType={}", userId, request.getQuizType());
        return R.ok("Quiz已开始", quizService.startQuiz(userId, request));
    }

    /**
     * 提交Quiz答案
     * 提交用户在当前步骤的答案，并返回下一个问题或结果
     *
     * @param userId  用户ID
     * @param request 提交答案请求
     * @return 更新后的Quiz进度
     */
    @PostMapping("/answer")
    @Operation(summary = "提交答案", description = "提交用户在当前步骤的答案，返回下一个问题或结果")
    public R<QuizResultResponse> submitAnswer(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody SubmitAnswerRequest request) {
        log.info("提交Quiz答案: userId={}, quizResultId={}, step={}",
                userId, request.getQuizResultId(), request.getStep());
        return R.ok("答案已提交", quizService.submitAnswer(userId, request));
    }

    /**
     * 完成Quiz
     * 标记Quiz流程完成，生成最终分析结果
     *
     * @param userId  用户ID
     * @param request 完成Quiz请求
     * @return 完成的Quiz结果，包含分析结果
     */
    @PostMapping("/complete")
    @Operation(summary = "完成Quiz", description = "标记Quiz流程完成，生成最终分析结果")
    public R<QuizResultResponse> completeQuiz(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CompleteQuizRequest request) {
        log.info("完成Quiz: userId={}, quizResultId={}", userId, request.getQuizResultId());
        return R.ok("Quiz已完成", quizService.completeQuiz(userId, request));
    }

    /**
     * 获取Quiz结果
     * 根据Quiz结果ID获取详细的Quiz结果
     *
     * @param userId  用户ID
     * @param id      Quiz结果ID
     * @return Quiz结果详情
     */
    @GetMapping("/result/{id}")
    @Operation(summary = "获取Quiz结果", description = "根据Quiz结果ID获取详细信息")
    public R<QuizResultResponse> getQuizResult(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Parameter(description = "Quiz结果ID", required = true)
            @PathVariable("id") Long id) {
        log.info("获取Quiz结果: userId={}, quizResultId={}", userId, id);
        return R.ok(quizService.getQuizResult(userId, id));
    }

    /**
     * 获取Quiz历史
     * 获取用户所有Quiz的历史记录
     *
     * @param userId 用户ID
     * @param page   页码（默认1）
     * @param size   每页大小（默认10）
     * @return Quiz历史分页列表
     */
    @GetMapping("/history")
    @Operation(summary = "获取Quiz历史", description = "获取用户所有Quiz的历史记录")
    public R<Object> getQuizHistory(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Parameter(description = "页码", example = "1")
            @RequestParam(value = "page", defaultValue = "1") int page,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(value = "size", defaultValue = "10") int size) {
        log.info("获取Quiz历史: userId={}, page={}, size={}", userId, page, size);
        return R.ok(quizService.getQuizHistory(userId, page, size));
    }

    /**
     * 获取Quiz进度
     * 获取用户某个类型Quiz的当前进度
     *
     * @param userId   用户ID
     * @param quizType Quiz类型
     * @return 当前Quiz进度
     */
    @GetMapping("/progress")
    @Operation(summary = "获取Quiz进度", description = "获取用户某个类型Quiz的当前进度")
    public R<QuizResultResponse> getQuizProgress(
            @Parameter(description = "用户ID", required = true)
            @RequestHeader("X-User-Id") Long userId,
            @Parameter(description = "Quiz类型", example = "body_type")
            @RequestParam("quizType") String quizType) {
        log.info("获取Quiz进度: userId={}, quizType={}", userId, quizType);
        QuizResultResponse progress = quizService.getQuizProgress(userId, quizType);
        if (progress == null) {
            return R.ok("暂无进行中的Quiz", null);
        }
        return R.ok(progress);
    }
}