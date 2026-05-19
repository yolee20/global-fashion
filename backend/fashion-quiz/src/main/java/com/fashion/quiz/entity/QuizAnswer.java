package com.fashion.quiz.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Quiz答案实体类
 * 存储用户每个Quiz步骤的详细答案
 *
 * @author Fashion Team
 */
@Data
@TableName("quiz_answers")
public class QuizAnswer {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Quiz结果ID
     */
    private Long quizResultId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 问题ID
     */
    private String questionId;

    /**
     * 答案内容
     */
    private String answer;

    /**
     * 答案类型：single（单选）/multiple（多选）/image（图片）/text（文本）
     */
    private String answerType;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}