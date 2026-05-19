package com.fashion.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户信息响应")
public class UserResponse {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "昵称")
    private String name;

    @Schema(description = "头像URL")
    private String avatarUrl;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "国家")
    private String country;

    @Schema(description = "语言")
    private String language;

    @Schema(description = "体型类型")
    private String bodyType;

    @Schema(description = "肤色")
    private String skinTone;

    @Schema(description = "风格偏好")
    private String stylePreferences;

    @Schema(description = "积分")
    private Integer points;

    @Schema(description = "VIP等级 0-普通 1-银卡 2-金卡")
    private Byte vipLevel;

    @Schema(description = "最后活跃时间")
    private java.time.LocalDateTime lastActiveTime;

    @Schema(description = "注册时间")
    private java.time.LocalDateTime createTime;
}