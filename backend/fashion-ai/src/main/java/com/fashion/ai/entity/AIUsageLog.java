package com.fashion.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI使用记录实体类
 * 记录用户使用AI功能的日志
 *
 * @author Fashion Team
 */
@Data
@TableName("ai_usage_log")
public class AIUsageLog {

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
     * 分析结果ID
     */
    private Long analysisResultId;

    /**
     * AI模型
     */
    private String model;

    /**
     * 调用类型：vision（图像分析）/chat（文本对话）
     */
    private String callType;

    /**
     * 输入token数
     */
    private Integer inputTokens;

    /**
     * 输出token数
     */
    private Integer outputTokens;

    /**
     * 消耗金额（分）
     */
    private Integer cost;

    /**
     * 调用耗时（毫秒）
     */
    private Long duration;

    /**
     * 状态：success（成功）/failed（失败）
     */
    private String status;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}