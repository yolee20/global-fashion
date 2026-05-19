package com.fashion.quiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Quiz结果响应DTO
 * 返回Quiz结果的详细信息
 *
 * @author Fashion Team
 */
@Data
@Builder
@Schema(description = "Quiz结果响应")
public class QuizResultResponse {

    /**
     * Quiz结果ID
     */
    @Schema(description = "Quiz结果ID")
    private Long id;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;

    /**
     * Quiz类型
     */
    @Schema(description = "Quiz类型")
    private String quizType;

    /**
     * 当前步骤
     */
    @Schema(description = "当前步骤")
    private Integer step;

    /**
     * 总步骤数
     */
    @Schema(description = "总步骤数")
    private Integer totalSteps;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private String status;

    /**
     * 答案列表
     */
    @Schema(description = "答案列表")
    private List<Map<String, Object>> answers;

    /**
     * 分析结果
     */
    @Schema(description = "分析结果")
    private Map<String, Object> result;

    /**
     * 完成时间
     */
    @Schema(description = "完成时间")
    private LocalDateTime completedTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}