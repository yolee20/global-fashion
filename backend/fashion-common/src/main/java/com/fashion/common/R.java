package com.fashion.common.result;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fashion.common.enums.BusinessCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "统一响应结果")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class R<T> implements Serializable {

    @Schema(description = "状态码 2xx成功 4xx客户端错误 5xx服务端错误 业务状态码见BusinessCode枚举")
    private Integer code;

    @Schema(description = "消息")
    private String message;

    @Schema(description = "数据")
    private T data;

    @Schema(description = "时间戳")
    private Long timestamp;

    private R() {
        this.timestamp = System.currentTimeMillis();
    }

    public static <T> R<T> ok() {
        R<T> r = new R<>();
        r.setCode(BusinessCode.SUCCESS.getCode());
        r.setMessage(BusinessCode.SUCCESS.getMessage());
        return r;
    }

    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.setCode(BusinessCode.SUCCESS.getCode());
        r.setMessage(BusinessCode.SUCCESS.getMessage());
        r.setData(data);
        return r;
    }

    public static <T> R<T> ok(String message, T data) {
        R<T> r = new R<>();
        r.setCode(BusinessCode.SUCCESS.getCode());
        r.setMessage(message);
        r.setData(data);
        return r;
    }

    public static <T> R<T> ok(BusinessCode businessCode) {
        R<T> r = new R<>();
        r.setCode(businessCode.getCode());
        r.setMessage(businessCode.getMessage());
        return r;
    }

    public static <T> R<T> ok(BusinessCode businessCode, T data) {
        R<T> r = new R<>();
        r.setCode(businessCode.getCode());
        r.setMessage(businessCode.getMessage());
        r.setData(data);
        return r;
    }

    public static <T> R<T> fail() {
        R<T> r = new R<>();
        r.setCode(BusinessCode.SYSTEM_ERROR.getCode());
        r.setMessage(BusinessCode.SYSTEM_ERROR.getMessage());
        return r;
    }

    public static <T> R<T> fail(String message) {
        R<T> r = new R<>();
        r.setCode(BusinessCode.SYSTEM_ERROR.getCode());
        r.setMessage(message);
        return r;
    }

    public static <T> R<T> fail(Integer code, String message) {
        R<T> r = new R<>();
        r.setCode(code);
        r.setMessage(message);
        return r;
    }

    public static <T> R<T> fail(BusinessCode businessCode) {
        R<T> r = new R<>();
        r.setCode(businessCode.getCode());
        r.setMessage(businessCode.getMessage());
        return r;
    }

    public static <T> R<T> fail(BusinessCode businessCode, String message) {
        R<T> r = new R<>();
        r.setCode(businessCode.getCode());
        r.setMessage(message);
        return r;
    }

    public static <T> R<T> badRequest(String message) {
        return fail(BusinessCode.BAD_REQUEST.getCode(), message);
    }

    public static <T> R<T> unauthorized() {
        return fail(BusinessCode.UNAUTHORIZED);
    }

    public static <T> R<T> unauthorized(String message) {
        return fail(BusinessCode.UNAUTHORIZED.getCode(), message);
    }

    public static <T> R<T> forbidden() {
        return fail(BusinessCode.FORBIDDEN);
    }

    public static <T> R<T> forbidden(String message) {
        return fail(BusinessCode.FORBIDDEN.getCode(), message);
    }

    public static <T> R<T> notFound() {
        return fail(BusinessCode.NOT_FOUND);
    }

    public static <T> R<T> notFound(String message) {
        return fail(BusinessCode.NOT_FOUND.getCode(), message);
    }

    public boolean isSuccess() {
        return BusinessCode.SUCCESS.getCode().equals(this.code);
    }

    public boolean isFail() {
        return !isSuccess();
    }
}
