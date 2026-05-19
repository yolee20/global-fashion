package com.fashion.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BusinessCode {

    SUCCESS(200, "操作成功"),

    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),

    USER_EMAIL_EXISTS(10001, "邮箱已被注册"),
    USER_EMAIL_NOT_EXISTS(10002, "邮箱不存在"),
    USER_PASSWORD_ERROR(10003, "密码错误"),
    USER_DISABLED(10004, "用户已被禁用"),
    USER_NOT_FOUND(10005, "用户不存在"),
    TOKEN_EXPIRED(10006, "Token已过期"),
    TOKEN_INVALID(10007, "Token无效"),
    TOKEN_BLACKLISTED(10008, "Token已被拉黑"),
    REFRESH_TOKEN_EXPIRED(10009, "刷新Token已过期"),

    QUIZ_NOT_FOUND(20001, "测验不存在"),
    QUIZ_ALREADY_COMPLETED(20002, "测验已完成"),
    QUIZ_ANSWER_ERROR(20003, "答题错误"),
    QUIZ_SESSION_EXPIRED(20004, "测验会话已过期"),
    QUIZ_QUESTION_NOT_FOUND(20005, "题目不存在"),

    AI_ANALYSIS_FAILED(30001, "AI分析失败"),
    AI_IMAGE_UPLOAD_FAILED(30002, "图片上传失败"),
    AI_RECOMMEND_FAILED(30003, "推荐生成失败"),
    AI_CHAT_FAILED(30004, "AI对话失败"),

    ORDER_NOT_FOUND(40001, "订单不存在"),
    ORDER_PAID(40002, "订单已支付"),
    ORDER_CANCELLED(40003, "订单已取消"),
    SUBSCRIPTION_NOT_FOUND(40004, "订阅不存在"),
    SUBSCRIPTION_EXPIRED(40005, "订阅已过期"),
    SUBSCRIPTION_ALREADY_CANCELLED(40006, "订阅已取消"),
    PAYMENT_FAILED(40007, "支付失败"),
    PAYMENT_METHOD_INVALID(40008, "支付方式无效"),
    PLAN_NOT_FOUND(40009, "套餐不存在"),

    NOTIFICATION_NOT_FOUND(50001, "通知不存在"),
    NOTIFICATION_ALREADY_READ(50002, "通知已读"),

    SYSTEM_ERROR(50000, "系统异常"),
    SYSTEM_BUSY(50001, "系统繁忙，请稍后重试"),
    DATA_CONVERSION_ERROR(50002, "数据转换异常"),
    DATABASE_ERROR(50003, "数据库异常"),
    REDIS_ERROR(50004, "缓存服务异常"),
    THIRD_PARTY_ERROR(50005, "第三方服务异常");

    private final Integer code;
    private final String message;

    public static BusinessCode fromCode(Integer code) {
        if (code == null) {
            return SYSTEM_ERROR;
        }
        for (BusinessCode businessCode : values()) {
            if (businessCode.code.equals(code)) {
                return businessCode;
            }
        }
        return SYSTEM_ERROR;
    }
}
