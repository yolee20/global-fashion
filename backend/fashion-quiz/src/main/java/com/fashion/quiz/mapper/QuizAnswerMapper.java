package com.fashion.quiz.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fashion.quiz.entity.QuizAnswer;
import org.apache.ibatis.annotations.Mapper;

/**
 * Quiz答案Mapper接口
 * 提供Quiz答案的数据库操作方法
 *
 * @author Fashion Team
 */
@Mapper
public interface QuizAnswerMapper extends BaseMapper<QuizAnswer> {

}