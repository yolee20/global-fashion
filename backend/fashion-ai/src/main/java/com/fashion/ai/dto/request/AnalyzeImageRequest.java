package com.fashion.ai.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 图像分析请求DTO
 * 用于上传图片进行AI分析
 *
 * @author Fashion Team
 */
@Data
@Schema(description = "图像分析请求")
public class AnalyzeImageRequest {

    /**
     * 图片URL
     */
    @NotBlank(message = "图片URL不能为空")
    @Schema(description = "图片URL", example = "https://example.com/image.jpg")
    private String imageUrl;

    /**
     * 图片类型：front（正面照）/side（侧面照）
     */
    @NotBlank(message = "图片类型不能为空")
    @Schema(description = "图片类型", example = "front")
    private String imageType;

    /**
     * 分析类型：body（体型分析）/outfit（穿搭分析）
     */
    @NotBlank(message = "分析类型不能为空")
    @Schema(description = "分析类型", example = "body")
    private String analysisType;

    /**
     * 用户ID（可选，如果未提供则从token获取）
     */
    @Schema(description = "用户ID")
    private Long userId;
}