package com.fashion.quiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 选项DTO
 * 问题的可选项
 *
 * @author Fashion Team
 */
@Data
@Builder
@Schema(description = "选项信息")
public class OptionDTO {

    /**
     * 选项ID
     */
    @Schema(description = "选项ID")
    private String optionId;

    /**
     * 选项内容
     */
    @Schema(description = "选项内容")
    private String content;

    /**
     * 选项图片URL
     */
    @Schema(description = "选项图片URL")
    private String imageUrl;

    /**
     * 选项描述
     */
    @Schema(description = "选项描述")
    private String description;
}