package com.fashion.quiz.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 提交Quiz答案请求DTO
 * 用于提交用户Quiz答案
 *
 * @author Fashion Team
 */
@Data
@Schema(description = "提交Quiz答案请求")
public class SubmitAnswerRequest {

    /**
     * Quiz结果ID
     */
    @NotNull(message = "Quiz结果ID不能为空")
    @Schema(description = "Quiz结果ID", example = "1")
    private Long quizResultId;

    /**
     * 当前步骤
     */
    @NotNull(message = "步骤不能为空")
    @Schema(description = "当前步骤", example = "1")
    private Integer step;

    /**
     * 问题ID
     */
    @NotBlank(message = "问题ID不能为空")
    @Schema(description = "问题ID", example = "q1")
    private String questionId;

    /**
     * 答案内容
     */
    @NotBlank(message = "答案不能为空")
    @Schema(description = "答案内容", example = "apple")
    private String answer;

    /**
     * 答案类型：single（单选）/multiple（多选）/image（图片）/text（文本）
     */
    @Schema(description = "答案类型", example = "single")
    private String answerType;
}