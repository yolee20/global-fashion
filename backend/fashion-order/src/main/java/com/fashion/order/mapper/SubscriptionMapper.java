package com.fashion.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fashion.order.entity.Subscription;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订阅Mapper接口
 * 提供订阅的数据库操作方法
 *
 * @author Fashion Team
 */
@Mapper
public interface SubscriptionMapper extends BaseMapper<Subscription> {

}