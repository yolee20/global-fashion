package com.fashion.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fashion.ai.entity.AIUsageLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI使用记录Mapper接口
 * 提供AI使用记录的数据库操作方法
 *
 * @author Fashion Team
 */
@Mapper
public interface AIUsageLogMapper extends BaseMapper<AIUsageLog> {

}