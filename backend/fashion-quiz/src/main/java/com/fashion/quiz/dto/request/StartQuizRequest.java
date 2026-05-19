package com.fashion.quiz.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 开始Quiz请求DTO
 * 用于创建新的Quiz流程
 *
 * @author Fashion Team
 */
@Data
@Schema(description = "开始Quiz请求")
public class StartQuizRequest {

    /**
     * Quiz类型：body_type（体型识别）/style（风格偏好）/scene（穿搭场景）
     */
    @NotBlank(message = "Quiz类型不能为空")
    @Schema(description = "Quiz类型", example = "body_type")
    private String quizType;
}