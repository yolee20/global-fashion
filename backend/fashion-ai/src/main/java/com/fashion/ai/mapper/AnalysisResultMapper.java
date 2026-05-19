package com.fashion.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fashion.ai.entity.AnalysisResult;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI分析结果Mapper接口
 * 提供AI分析结果的数据库操作方法
 *
 * @author Fashion Team
 */
@Mapper
public interface AnalysisResultMapper extends BaseMapper<AnalysisResult> {

}