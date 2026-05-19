package com.fashion.common.datasource;

import lombok.Getter;

/**
 * 数据源枚举
 * 定义系统中所有可用的数据源
 */
@Getter
public enum DataSourceType {

    /**
     * 用户服务数据库
     */
    USER("user", "fashion_user"),

    /**
     * Quiz服务数据库
     */
    QUIZ("quiz", "fashion_quiz"),

    /**
     * AI服务数据库
     */
    AI("ai", "fashion_ai"),

    /**
     * 订单服务数据库
     */
    ORDER("order", "fashion_order"),

    /**
     * 通知服务数据库
     */
    NOTIFICATION("notification", "fashion_notification"),

    /**
     * 默认数据源（当前服务的主数据源）
     */
    DEFAULT("default", "default");

    /**
     * 数据源key
     */
    private final String key;

    /**
     * 数据库名称
     */
    private final String databaseName;

    DataSourceType(String key, String databaseName) {
        this.key = key;
        this.databaseName = databaseName;
    }

    /**
     * 根据key获取数据源类型
     *
     * @param key 数据源key
     * @return 数据源类型
     */
    public static DataSourceType fromKey(String key) {
        for (DataSourceType type : values()) {
            if (type.key.equalsIgnoreCase(key)) {
                return type;
            }
        }
        return DEFAULT;
    }
}