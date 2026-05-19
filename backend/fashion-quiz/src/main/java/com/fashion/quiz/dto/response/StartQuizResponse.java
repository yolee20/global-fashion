package com.fashion.quiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 开始Quiz响应DTO
 * 返回新创建的Quiz信息
 *
 * @author Fashion Team
 */
@Data
@Builder
@Schema(description = "开始Quiz响应")
public class StartQuizResponse {

    /**
     * Quiz结果ID
     */
    @Schema(description = "Quiz结果ID")
    private Long quizResultId;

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
     * 当前问题
     */
    @Schema(description = "当前问题")
    private QuestionDTO currentQuestion;
}