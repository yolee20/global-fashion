package com.fashion.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fashion.order.entity.PaymentHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 支付历史Mapper接口
 * 提供支付历史的数据库操作方法
 *
 * @author Fashion Team
 */
@Mapper
public interface PaymentHistoryMapper extends BaseMapper<PaymentHistory> {

}