package com.fashion.quiz.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 完成Quiz请求DTO
 * 用于标记Quiz流程完成并生成结果
 *
 * @author Fashion Team
 */
@Data
@Schema(description = "完成Quiz请求")
public class CompleteQuizRequest {

    /**
     * Quiz结果ID
     */
    @NotNull(message = "Quiz结果ID不能为空")
    @Schema(description = "Quiz结果ID", example = "1")
    private Long quizResultId;

    /**
     * 是否跳过AI分析
     */
    @Schema(description = "是否跳过AI分析", example = "false")
    private Boolean skipAiAnalysis;
}