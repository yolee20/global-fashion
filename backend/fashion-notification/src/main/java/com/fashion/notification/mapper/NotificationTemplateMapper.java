package com.fashion.notification.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fashion.notification.entity.NotificationTemplate;
import org.apache.ibatis.annotations.Mapper;

/**
 * 通知模板Mapper接口
 * 提供通知模板的数据库操作方法
 *
 * @author Fashion Team
 */
@Mapper
public interface NotificationTemplateMapper extends BaseMapper<NotificationTemplate> {

}