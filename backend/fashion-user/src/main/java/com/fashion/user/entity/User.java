package com.fashion.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fashion.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("users")
public class User extends BaseEntity {

    private String email;

    private String password;

    private String name;

    private String avatarUrl;

    private String phone;

    private String country;

    private String language;

    private String bodyType;

    private String skinTone;

    private String stylePreferences;

    private Integer points;

    private Byte vipLevel;

    private java.time.LocalDateTime lastActiveTime;
}