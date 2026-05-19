package com.fashion.common.datasource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

import javax.annotation.PostConstruct;

/**
 * 动态数据源路由
 * 支持在运行时切换不同的数据源
 */
public class DynamicDataSource extends AbstractRoutingDataSource {

    /**
     * 数据源上下文持有者
     * 使用ThreadLocal确保线程安全
     */
    private static final ThreadLocal<String> DATA_SOURCE_CONTEXT = new ThreadLocal<>();

    /**
     * 当前服务名称，用于确定默认数据源
     */
    @Value("${spring.application.name}")
    private String applicationName;

    /**
     * 初始化时设置默认数据源
     */
    @PostConstruct
    public void init() {
        String defaultKey = determineDefaultDataSource(applicationName);
        setDataSourceKey(defaultKey);
        DynamicDataSourceHolder.setDefaultDataSourceKey(defaultKey);
    }

    /**
     * 设置当前线程使用的数据源key
     *
     * @param dataSourceKey 数据源key
     */
    public static void setDataSourceKey(String dataSourceKey) {
        DATA_SOURCE_CONTEXT.set(dataSourceKey);
    }

    /**
     * 获取当前线程的数据源key
     *
     * @return 数据源key
     */
    public static String getDataSourceKey() {
        return DATA_SOURCE_CONTEXT.get();
    }

    /**
     * 清除当前线程的数据源key（恢复到默认数据源）
     */
    public static void clearDataSourceKey() {
        String defaultKey = DynamicDataSourceHolder.getDefaultDataSourceKey();
        DATA_SOURCE_CONTEXT.set(defaultKey);
    }

    /**
     * 确定当前使用的数据源
     *
     * @return 数据源key
     */
    @Override
    protected Object determineCurrentLookupKey() {
        String key = getDataSourceKey();
        if (key == null) {
            // 如果没有设置，返回默认数据源
            return DynamicDataSourceHolder.getDefaultDataSourceKey();
        }
        return key;
    }

    /**
     * 根据服务名称确定默认数据源
     *
     * @param appName 应用名称
     * @return 默认数据源key
     */
    private String determineDefaultDataSource(String appName) {
        if (appName == null) {
            return DataSourceType.DEFAULT.getKey();
        }

        return switch (appName) {
            case "fashion-user" -> DataSourceType.USER.getKey();
            case "fashion-quiz" -> DataSourceType.QUIZ.getKey();
            case "fashion-ai" -> DataSourceType.AI.getKey();
            case "fashion-order" -> DataSourceType.ORDER.getKey();
            case "fashion-notification" -> DataSourceType.NOTIFICATION.getKey();
            default -> DataSourceType.DEFAULT.getKey();
        };
    }

    /**
     * 持有默认数据源key的静态内部类
     */
    private static class DynamicDataSourceHolder {
        private static volatile String defaultDataSourceKey = DataSourceType.DEFAULT.getKey();

        public static String getDefaultDataSourceKey() {
            return defaultDataSourceKey;
        }

        public static void setDefaultDataSourceKey(String key) {
            defaultDataSourceKey = key;
        }
    }
}