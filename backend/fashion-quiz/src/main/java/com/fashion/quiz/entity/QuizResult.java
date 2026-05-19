package com.fashion.quiz.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Quiz结果实体类
 * 存储用户完成Quiz后的结果数据
 *
 * @author Fashion Team
 */
@Data
@TableName("quiz_results")
public class QuizResult {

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
     * Quiz类型：body_type（体型识别）/style（风格偏好）/scene（穿搭场景）
     */
    private String quizType;

    /**
     * 当前步骤（1-5步）
     */
    private Integer step;

    /**
     * 回答内容（JSON格式）
     */
    private String answers;

    /**
     * 分析结果（JSON格式）
     */
    private String result;

    /**
     * 状态：in_progress（进行中）/completed（已完成）
     */
    private String status;

    /**
     * 完成时间
     */
    private LocalDateTime completedTime;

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