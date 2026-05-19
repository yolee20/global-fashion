package com.fashion.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户信息更新请求")
public class UpdateUserRequest {

    @Schema(description = "昵称")
    private String name;

    @Schema(description = "头像URL")
    private String avatarUrl;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "体型类型")
    private String bodyType;

    @Schema(description = "肤色")
    private String skinTone;

    @Schema(description = "风格偏好JSON")
    private String stylePreferences;
}