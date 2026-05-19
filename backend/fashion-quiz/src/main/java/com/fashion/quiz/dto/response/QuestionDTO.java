package com.fashion.quiz.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 问题DTO
 * 包含问题的详细信息和选项
 *
 * @author Fashion Team
 */
@Data
@Builder
@Schema(description = "问题信息")
public class QuestionDTO {

    /**
     * 问题ID
     */
    @Schema(description = "问题ID")
    private String questionId;

    /**
     * 问题内容
     */
    @Schema(description = "问题内容")
    private String content;

    /**
     * 问题类型：single（单选）/multiple（多选）/image（图片）/text（文本）
     */
    @Schema(description = "问题类型")
    private String type;

    /**
     * 选项列表（如果有）
     */
    @Schema(description = "选项列表")
    private List<OptionDTO> options;

    /**
     * 是否必答
     */
    @Schema(description = "是否必答")
    private Boolean required;

    /**
     * 帮助提示
     */
    @Schema(description = "帮助提示")
    private String hint;

    /**
     * 图片URL（如果有）
     */
    @Schema(description = "图片URL")
    private String imageUrl;
}