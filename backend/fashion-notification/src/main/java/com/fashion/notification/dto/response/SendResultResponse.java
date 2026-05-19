package com.fashion.notification.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 发送结果响应DTO
 * 返回通知发送的结果
 *
 * @author Fashion Team
 */
@Data
@Builder
@Schema(description = "发送结果响应")
public class SendResultResponse {

    /**
     * 发送成功数量
     */
    @Schema(description = "发送成功数量")
    private Integer successCount;

    /**
     * 发送失败数量
     */
    @Schema(description = "发送失败数量")
    private Integer failureCount;

    /**
     * 总发送数量
     */
    @Schema(description = "总发送数量")
    private Integer totalCount;

    /**
     * 失败的错误信息
     */
    @Schema(description = "失败的错误信息")
    private java.util.List<String> errors;
}