package com.fashion.ai.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 穿搭推荐请求DTO
 * 用于获取穿搭推荐
 *
 * @author Fashion Team
 */
@Data
@Schema(description = "穿搭推荐请求")
public class OutfitRecommendationRequest {

    /**
     * 体型类型
     */
    @NotBlank(message = "体型类型不能为空")
    @Schema(description = "体型类型", example = "hourglass")
    private String bodyType;

    /**
     * 风格偏好
     */
    @Schema(description = "风格偏好", example = "casual")
    private String stylePreference;

    /**
     * 场景：daily（日常）/work（工作）/date（约会）/special（特殊场合）
     */
    @NotBlank(message = "场景不能为空")
    @Schema(description = "场景", example = "daily")
    private String scene;

    /**
     * 颜色偏好
     */
    @Schema(description = "颜色偏好")
    private String colorPreference;

    /**
     * 季节：spring/summer/autumn/winter
     */
    @Schema(description = "季节", example = "summer")
    private String season;
}