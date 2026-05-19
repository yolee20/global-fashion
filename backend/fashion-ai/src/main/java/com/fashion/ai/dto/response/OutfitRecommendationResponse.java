package com.fashion.ai.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 穿搭推荐响应DTO
 * 返回AI生成的穿搭推荐
 *
 * @author Fashion Team
 */
@Data
@Builder
@Schema(description = "穿搭推荐响应")
public class OutfitRecommendationResponse {

    /**
     * 推荐ID
     */
    @Schema(description = "推荐ID")
    private String recommendationId;

    /**
     * 场景
     */
    @Schema(description = "场景")
    private String scene;

    /**
     * 推荐穿搭
     */
    @Schema(description = "推荐穿搭")
    private List<OutfitItem> outfits;

    /**
     * 搭配建议
     */
    @Schema(description = "搭配建议")
    private String advice;

    /**
     * 生成时间
     */
    @Schema(description = "生成时间")
    private String generatedAt;

    /**
     * 穿搭单品DTO
     */
    @Data
    @Builder
    @Schema(description = "穿搭单品")
    public static class OutfitItem {

        /**
         * 单品名称
         */
        @Schema(description = "单品名称")
        private String name;

        /**
         * 单品类型
         */
        @Schema(description = "单品类型")
        private String category;

        /**
         * 颜色
         */
        @Schema(description = "颜色")
        private String color;

        /**
         * 风格标签
         */
        @Schema(description = "风格标签")
        private List<String> tags;

        /**
         * 商品图片URL（可选）
         */
        @Schema(description = "商品图片URL")
        private String imageUrl;

        /**
         * 价格区间（可选）
         */
        @Schema(description = "价格区间")
        private String priceRange;

        /**
         * 购买链接（可选）
         */
        @Schema(description = "购买链接")
        private String purchaseUrl;
    }
}