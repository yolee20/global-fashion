package com.fashion.ai.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 分析结果响应DTO
 * 返回AI图像分析的结果
 *
 * @author Fashion Team
 */
@Data
@Builder
@Schema(description = "AI分析结果响应")
public class AnalysisResultResponse {

    /**
     * 分析结果ID
     */
    @Schema(description = "分析结果ID")
    private Long id;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;

    /**
     * 图片类型
     */
    @Schema(description = "图片类型")
    private String imageType;

    /**
     * 分析类型
     */
    @Schema(description = "分析类型")
    private String analysisType;

    /**
     * 体型类型（体型分析时返回）
     */
    @Schema(description = "体型类型")
    private String bodyType;

    /**
     * 分析置信度
     */
    @Schema(description = "分析置信度")
    private BigDecimal score;

    /**
     * 详细分析结果
     */
    @Schema(description = "详细分析结果")
    private AnalysisDetail detail;

    /**
     * 分析时间
     */
    @Schema(description = "分析时间")
    private LocalDateTime createTime;

    /**
     * 分析结果DTO
     */
    @Data
    @Builder
    @Schema(description = "详细分析结果")
    public static class AnalysisDetail {

        /**
         * 身材比例分析
         */
        @Schema(description = "身材比例分析")
        private BodyProportion bodyProportion;

        /**
         * 优点强调建议
         */
        @Schema(description = "优点强调建议")
        private String strengthsAdvice;

        /**
         * 改进建议
         */
        @Schema(description = "改进建议")
        private String improvementAdvice;

        /**
         * 适合的服装版型
         */
        @Schema(description = "适合的服装版型")
        private List<String> recommendedSilhouettes;

        /**
         * 适合的颜色
         */
        @Schema(description = "适合的颜色")
        private List<String> recommendedColors;
    }

    /**
     * 身材比例分析DTO
     */
    @Data
    @Builder
    @Schema(description = "身材比例分析")
    public static class BodyProportion {

        /**
         * 肩宽
         */
        @Schema(description = "肩宽")
        private String shoulderWidth;

        /**
         * 腰宽
         */
        @Schema(description = "腰宽")
        private String waistWidth;

        /**
         * 臀宽
         */
        @Schema(description = "臀宽")
        private String hipWidth;

        /**
         * 身高比例
         */
        @Schema(description = "身高比例")
        private String heightRatio;

        /**
         * 腿身比例
         */
        @Schema(description = "腿身比例")
        private String legBodyRatio;
    }
}