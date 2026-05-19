package com.fashion.notification.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fashion.notification.entity.Notification;
import org.apache.ibatis.annotations.Mapper;

/**
 * 通知Mapper接口
 * 提供通知的数据库操作方法
 *
 * @author Fashion Team
 */
@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {

}