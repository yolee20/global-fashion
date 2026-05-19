package com.fashion.common.datasource;

import com.zaxxer.hikari.HikariDataSource;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * 多数据源配置属性
 * 支持配置多个数据源连接信息
 */
@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "spring.datasource")
public class MultiDataSourceProperties {

    /**
     * 默认数据源配置
     */
    private DataSourceConfig user = new DataSourceConfig();

    /**
     * Quiz服务数据源配置
     */
    private DataSourceConfig quiz = new DataSourceConfig();

    /**
     * AI服务数据源配置
     */
    private DataSourceConfig ai = new DataSourceConfig();

    /**
     * 订单服务数据源配置
     */
    private DataSourceConfig order = new DataSourceConfig();

    /**
     * 通知服务数据源配置
     */
    private DataSourceConfig notification = new DataSourceConfig();

    /**
     * 构建所有数据源
     *
     * @return 数据源映射
     */
    public Map<Object, Object> buildDataSources() {
        Map<Object, Object> dataSources = new HashMap<>();

        // 用户服务数据源
        if (user.isEnabled()) {
            dataSources.put(DataSourceType.USER.getKey(), createDataSource(user, "User"));
        }

        // Quiz服务数据源
        if (quiz.isEnabled()) {
            dataSources.put(DataSourceType.QUIZ.getKey(), createDataSource(quiz, "Quiz"));
        }

        // AI服务数据源
        if (ai.isEnabled()) {
            dataSources.put(DataSourceType.AI.getKey(), createDataSource(ai, "AI"));
        }

        // 订单服务数据源
        if (order.isEnabled()) {
            dataSources.put(DataSourceType.ORDER.getKey(), createDataSource(order, "Order"));
        }

        // 通知服务数据源
        if (notification.isEnabled()) {
            dataSources.put(DataSourceType.NOTIFICATION.getKey(), createDataSource(notification, "Notification"));
        }

        log.info("已配置 {} 个数据源", dataSources.size());
        return dataSources;
    }

    /**
     * 创建HikariCP数据源
     *
     * @param config 数据源配置
     * @param name   数据源名称
     * @return HikariDataSource
     */
    private HikariDataSource createDataSource(DataSourceConfig config, String name) {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setDriverClassName(config.getDriverClassName());
        dataSource.setJdbcUrl(config.getUrl());
        dataSource.setUsername(config.getUsername());
        dataSource.setPassword(config.getPassword());
        dataSource.setMinimumIdle(config.getMinimumIdle());
        dataSource.setMaximumPoolSize(config.getMaximumPoolSize());
        dataSource.setIdleTimeout(config.getIdleTimeout());
        dataSource.setConnectionTimeout(config.getConnectionTimeout());
        dataSource.setMaxLifetime(config.getMaxLifetime());
        dataSource.setPoolName("Fashion" + name + "HikariCP");

        log.info("创建数据源: {} - {}", name, config.getUrl());
        return dataSource;
    }

    /**
     * 单数据源配置
     */
    @Data
    public static class DataSourceConfig {
        /**
         * 是否启用
         */
        private boolean enabled = true;

        /**
         * JDBC URL
         */
        private String url;

        /**
         * 用户名
         */
        private String username;

        /**
         * 密码
         */
        private String password;

        /**
         * 驱动类名
         */
        private String driverClassName = "com.mysql.cj.jdbc.Driver";

        /**
         * 最小空闲连接数
         */
        private int minimumIdle = 5;

        /**
         * 最大连接数
         */
        private int maximumPoolSize = 20;

        /**
         * 空闲超时时间（毫秒）
         */
        private long idleTimeout = 30000;

        /**
         * 连接超时时间（毫秒）
         */
        private long connectionTimeout = 30000;

        /**
         * 连接最大生命周期（毫秒）
         */
        private long maxLifetime = 1800000;
    }
}