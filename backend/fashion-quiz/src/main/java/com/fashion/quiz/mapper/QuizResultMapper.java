package com.fashion.quiz.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fashion.quiz.entity.QuizResult;
import org.apache.ibatis.annotations.Mapper;

/**
 * Quiz结果Mapper接口
 * 提供Quiz结果的数据库操作方法
 *
 * @author Fashion Team
 */
@Mapper
public interface QuizResultMapper extends BaseMapper<QuizResult> {

}