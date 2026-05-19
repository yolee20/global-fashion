package com.fashion.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI分析结果实体类
 * 存储AI对用户照片的分析结果
 *
 * @author Fashion Team
 */
@Data
@TableName("analysis_results")
public class AnalysisResult {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 订阅ID（关联扣费）
     */
    private Long subscriptionId;

    /**
     * 图片URL
     */
    private String imageUrl;

    /**
     * 图片类型：front（正面照）/side（侧面照）
     */
    private String imageType;

    /**
     * 分析类型：body（体型分析）/outfit（穿搭分析）
     */
    private String analysisType;

    /**
     * 分析结果（JSON格式）
     */
    private String result;

    /**
     * 体型类型（分析结果）
     */
    private String bodyType;

    /**
     * 分析置信度
     */
    private BigDecimal score;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 是否删除：0-未删除，1-已删除
     */
    private Integer isDelete;
}